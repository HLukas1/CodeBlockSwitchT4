package io.github.hlukas1.codeblockswitcht4.car;

import android.app.PendingIntent;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import android.os.SystemClock;
import android.support.v4.media.MediaBrowserCompat.MediaItem;
import android.support.v4.media.MediaDescriptionCompat;
import android.support.v4.media.MediaMetadataCompat;
import android.support.v4.media.session.MediaSessionCompat;
import android.support.v4.media.session.PlaybackStateCompat;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.media.MediaBrowserServiceCompat;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import io.github.hlukas1.codeblockswitcht4.Link;
import io.github.hlukas1.codeblockswitcht4.MainActivity;

/**
 * T4 als Medien-App für Android Auto. Nur diese App-Art erlaubt Android Auto ohne
 * Google Play (Entwicklermodus, "Unbekannte Quellen"). Es wird nie Ton abgespielt:
 * Das "Albumcover" zeigt die Messwerte, "Weiter" und "Zurück" blättern.
 *
 * Antippen eines Eintrags ist für Android Auto "abspielen". Deshalb liegt alles, was
 * etwas im Auto ändert, hinter einem Ordner, der zuerst geöffnet werden muss.
 */
public final class T4MediaService extends MediaBrowserServiceCompat implements Link.Listener {

    private static final String AUTO = "com.google.android.projection.gearhead";
    private static final String ROOT = "root";
    private static final int PER_PAGE = 6;
    private static final int BLOCKS = 20;
    private static final int[] COMMON = {1, 3, 6, 10, 11, 15};
    private static final String SERVICE_CHANNELS = "2,40,41,42,43,44,45";
    private static final String[][] SERVICE_NAMES = {
            {"2", "Service-Anzeige"}, {"40", "Strecke seit Service"}, {"41", "Zeit seit Service"},
            {"42", "Mindeststrecke"}, {"43", "Höchststrecke"}, {"44", "Höchstzeit"}, {"45", "Ölqualität"}};
    private static final String CYCLE = "Zündung aus- und wieder einschalten, damit die Änderung wirksam wird.";

    /** Gelesener Fehlerspeicher eines Steuergeräts (oder aller zusammen). */
    private static final class Faults {
        String status = "Noch nicht gelesen";
        final List<String> ecus = new ArrayList<>();
        final List<JSONObject> list = new ArrayList<>();

        void add(String ecu, JSONObject data) throws JSONException {
            JSONArray a = data.getJSONArray("faults");
            for (int i = 0; i < a.length(); i++) {
                ecus.add(ecu);
                list.add(a.getJSONObject(i));
            }
        }
    }

    private final Handler handler = new Handler(Looper.getMainLooper());
    private Link link;
    private MediaSessionCompat session;
    private boolean held;
    private boolean playing;
    private int round;
    private String current = "live/o/0";
    private String drawn = "";
    MediaMetadataCompat shown;    // zuletzt gezeigtes Bild mit Titel
    private final Map<String, String> listed = new HashMap<>();

    // Kurze Meldung statt des normalen Bildes
    private String note;
    private long noteUntil;

    private JSONObject live;
    private JSONObject mwb;
    private int writing;          // gewünschter Codeblock, solange geschrieben wird
    private long writingUntil;

    private final Map<String, Faults> faults = new HashMap<>();
    private int scan = -1;        // "Alle Steuergeräte": nacheinander lesen
    private boolean scanStarted;
    private int unreachable;

    private final Map<Integer, Integer> service = new TreeMap<>();   // null = Kanal nicht vorhanden
    private String serviceStatus = "Noch nicht gelesen";
    private int serviceSeq;
    private boolean serviceWaiting, serviceWrite;

    // ---------- Dienst ----------

    @Override
    public void onCreate() {
        super.onCreate();
        link = Link.get(this);
        link.addListener(this);

        session = new MediaSessionCompat(this, "T4");
        session.setCallback(new MediaSessionCompat.Callback() {
            @Override
            public void onPlay() {
                start();
            }

            @Override
            public void onPause() {
                pause();
            }

            @Override
            public void onStop() {
                pause();
            }

            @Override
            public void onSkipToNext() {
                skip(1);
            }

            @Override
            public void onSkipToPrevious() {
                skip(-1);
            }

            @Override
            public void onPlayFromSearch(String query, Bundle extras) {
                play("live/o/0");   // per Sprache nie etwas umschalten
            }

            @Override
            public void onPlayFromMediaId(String id, Bundle extras) {
                // Auch andere Apps können Mediensitzungen steuern, ins Auto schreiben darf nur Android Auto
                if (Build.VERSION.SDK_INT >= 28
                        && !allowed(session.getCurrentControllerInfo().getPackageName())) return;
                play(id);
            }
        });
        session.setSessionActivity(PendingIntent.getActivity(this, 0,
                new Intent(this, MainActivity.class), PendingIntent.FLAG_IMMUTABLE));
        setSessionToken(session.getSessionToken());
        draw();
        publishState();
    }

    @Override
    public void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        playing = false;
        round++;
        link.removeListener(this);
        link.release(this);
        session.release();
        super.onDestroy();
    }

    private boolean allowed(String caller) {
        return AUTO.equals(caller) || getPackageName().equals(caller);
    }

    @Nullable
    @Override
    public BrowserRoot onGetRoot(@NonNull String caller, int uid, @Nullable Bundle hints) {
        String[] owned = getPackageManager().getPackagesForUid(uid);
        boolean real = uid == Process.myUid() || owned != null && java.util.Arrays.asList(owned).contains(caller);
        if (!real || !allowed(caller)) return null;
        hold();
        return new BrowserRoot(ROOT, null);
    }

    @Override
    public void onLoadChildren(@NonNull String parent, @NonNull Result<List<MediaItem>> result) {
        List<MediaItem> items = children(parent);
        listed.put(parent, signature(items));
        result.sendResult(items);
        if ((parent.equals("live") || parent.startsWith("cb")) && !playing) fetchLive();
    }

    private void hold() {
        if (held) return;
        held = true;
        link.acquire(this, false);
        fetchLive();
    }

    private void fetchLive() {
        if (!ready()) return;
        link.request("GET", "/api/live", (status, body) -> {
            if (status != 200) return;
            try {
                live = new JSONObject(body);
            } catch (JSONException e) {
                return;
            }
            refreshLists();
            draw();
        });
    }

    @Override
    public void onLinkState(Link.State state) {
        if (state == Link.State.READY && !playing) fetchLive();
        poll();
        draw();
    }

    private boolean ready() {
        return link.state() == Link.State.READY;
    }

    // ---------- Wiedergabe ----------

    private void start() {
        hold();
        playing = true;
        session.setActive(true);
        publishState();
        draw();
        poll();
    }

    void pause() {
        playing = false;
        scan = -1;
        poll();
        publishState();
    }

    private void publishState() {
        session.setPlaybackState(new PlaybackStateCompat.Builder()
                .setActions(PlaybackStateCompat.ACTION_PLAY | PlaybackStateCompat.ACTION_PAUSE
                        | PlaybackStateCompat.ACTION_PLAY_PAUSE | PlaybackStateCompat.ACTION_STOP
                        | PlaybackStateCompat.ACTION_PLAY_FROM_MEDIA_ID | PlaybackStateCompat.ACTION_PLAY_FROM_SEARCH
                        | PlaybackStateCompat.ACTION_SKIP_TO_NEXT | PlaybackStateCompat.ACTION_SKIP_TO_PREVIOUS)
                .setState(playing ? PlaybackStateCompat.STATE_PLAYING : PlaybackStateCompat.STATE_PAUSED,
                        PlaybackStateCompat.PLAYBACK_POSITION_UNKNOWN, playing ? 1 : 0)
                .build());
    }

    private static String tail(String id) {
        return id.substring(id.lastIndexOf('/') + 1);
    }

    private static int number(String id) {
        return Integer.parseInt(tail(id));
    }

    /** Antippen eines Eintrags: Befehl ausführen (falls es einer ist) und das passende Bild zeigen. */
    void play(String id) {
        note = null;
        String shown = id;
        if (id.startsWith("cb/do/")) {
            shown = "cb/status";
            int to = number(id);
            if (to != 2 && to != 3) return;
            writing = to;
            writingUntil = SystemClock.uptimeMillis() + 20000;
            post("/api/codeblock?to=" + to, () -> writing = 0);
        } else if (id.equals("cb/ack")) {
            shown = "cb/status";
            post("/api/codeblock/ack", () -> {
            });
        } else if (id.startsWith("fread/")) {
            readFaults(tail(id));
        } else if (id.startsWith("fclear/")) {
            String ecu = tail(id);
            shown = "fread/" + ecu;
            scan = -1;
            faults(ecu).status = "Wird gelöscht …";
            post("/api/faults/clear?addr=" + ecu, () -> faults(ecu).status = "Nicht gelöscht");
        } else if (id.equals("svc/read")) {
            shown = "svc/show";
            service("/api/adapt/read?ch=" + SERVICE_CHANNELS, false);
        } else if (id.equals("svc/do")) {
            shown = "svc/show";
            service("/api/adapt/write?ch=2&v=0", true);
        }
        if (!shown.startsWith("fread/")) scan = -1;
        current = shown;
        start();
    }

    /** Nachbarn des aktuellen Bildes, darin blättern "Weiter" und "Zurück". */
    private List<String> siblings() {
        List<String> out = new ArrayList<>();
        if (current.startsWith("live/")) {
            JSONArray items = items();
            for (int p = 0; p == 0 || p * PER_PAGE < items.length(); p++) out.add("live/o/" + p);
            for (int i = 0; i < items.length(); i++) out.add("live/v/" + items.optJSONObject(i).optInt("id"));
        } else if (current.startsWith("mwb/")) {
            for (int i = 1; i <= 255; i++) out.add("mwb/" + i);
        } else if (current.startsWith("fread/") || current.startsWith("fe/")) {
            String key = current.split("/")[1];
            out.add("fread/" + key);
            for (int i = 0; i < faults(key).list.size(); i++) out.add("fe/" + key + "/" + i);
        } else {
            out.add(current);
        }
        return out;
    }

    void skip(int by) {
        if (scan >= 0) return;   // erst fertig lesen
        List<String> all = siblings();
        int at = Math.max(0, all.indexOf(current));
        current = all.get(Math.floorMod(at + by, all.size()));
        note = null;
        start();
    }

    // ---------- Befehle und Abfragen ----------

    private void showNote(String text) {
        note = text;
        noteUntil = SystemClock.uptimeMillis() + 5000;
        draw();
        handler.postDelayed(this::draw, 5100);
    }

    private static String reason(int status, String body) {
        if (status == 0) return "Gerät nicht erreichbar";
        String fallback = status == 409 ? "Gerät ist gerade beschäftigt" : "Abgelehnt";
        try {
            return new JSONObject(body).optString("msg", fallback);
        } catch (JSONException e) {
            return fallback;
        }
    }

    private void post(String url, Runnable failed) {
        link.request("POST", url, (status, body) -> {
            if (status < 200 || status >= 300) {
                failed.run();
                showNote(reason(status, body));
            }
            poll();
        });
    }

    private void readFaults(String ecu) {
        faults.put(ecu, new Faults());
        if (Ecus.ALL.equals(ecu)) {
            scan = 0;
            scanStarted = false;
            unreachable = 0;
        } else {
            scan = -1;
            faults(ecu).status = "Wird gelesen …";
            post("/api/faults/read?addr=" + ecu, () -> faults(ecu).status = "Nicht gelesen");
        }
    }

    private void service(String url, boolean write) {
        if (serviceWaiting) return;
        serviceWaiting = true;
        serviceWrite = write;
        Runnable failed = () -> {
            serviceWaiting = false;
            serviceStatus = "Nicht ausgeführt";
        };
        // Erst den Zählerstand holen, daran ist später das Ergebnis zu erkennen
        link.request("GET", "/api/adapt", (status, body) -> {
            try {
                if (status != 200) throw new JSONException("Status " + status);
                serviceSeq = new JSONObject(body).getInt("seq");
            } catch (JSONException e) {
                failed.run();
                showNote(reason(status, body));
                return;
            }
            post(url, failed);
        });
    }

    @Nullable
    private String pollUrl() {
        if (current.startsWith("live/") || current.startsWith("cb/")) return "/api/live";
        if (current.startsWith("mwb/")) return "/api/mwb?group=" + number(current);
        if (current.startsWith("svc/")) return "/api/adapt";
        if (current.startsWith("fread/")) {
            if (scan >= 0) return "/api/faults?addr=" + Ecus.LIST[scan][0];
            if (!Ecus.ALL.equals(tail(current))) return "/api/faults?addr=" + tail(current);
        }
        return null;
    }

    private void poll() {
        handler.removeCallbacks(pollLater);
        int mine = ++round;
        String url = pollUrl();
        if (!playing || !ready() || url == null) return;
        link.request("GET", url, (status, body) -> {
            if (!playing || mine != round) return;
            if (status == 200) {
                try {
                    onData(url, new JSONObject(body));
                } catch (JSONException e) {
                    // unvollständige Antwort: alte Werte behalten
                }
            }
            refreshLists();
            draw();
            handler.postDelayed(pollLater, 1000);
        });
    }

    private final Runnable pollLater = this::poll;

    private void onData(String url, JSONObject d) throws JSONException {
        if (url.startsWith("/api/live")) {
            live = d;
            if (writing != 0 && (d.optBoolean("cbCycle") || !d.optString("cbErr").isEmpty()
                    || d.optInt("coding") == writing || SystemClock.uptimeMillis() > writingUntil)) writing = 0;
        } else if (url.startsWith("/api/mwb")) {
            mwb = d;
        } else if (url.startsWith("/api/adapt")) {
            onService(d);
        } else {
            onFaults(d);
        }
    }

    private void onFaults(JSONObject d) throws JSONException {
        boolean running = d.optBoolean("running");
        if (scan >= 0) {
            if (running) return;
            String ecu = Ecus.LIST[scan][0];
            if (!scanStarted) {
                scanStarted = true;
                link.request("POST", "/api/faults/read?addr=" + ecu, (status, body) -> {
                    if (status != 202) scanStarted = false;   // beschäftigt: gleich nochmal
                });
                return;
            }
            if (!d.optString("addr").equals(ecu)) return;
            Faults all = faults(Ecus.ALL);
            if (d.optBoolean("valid")) all.add(ecu, d);
            else unreachable++;
            scanStarted = false;
            if (++scan == Ecus.LIST.length) {
                scan = -1;
                all.status = all.list.size() + " Fehler" + (unreachable > 0 ? ", " + unreachable + " nicht erreichbar" : "");
            }
            return;
        }
        String ecu = tail(current);
        if (running) {
            faults(ecu).status = d.optString("status");
        } else if (d.optString("addr").equals(ecu)) {
            Faults f = new Faults();
            f.status = d.optString("status");
            f.add(ecu, d);
            faults.put(ecu, f);
        }
    }

    private void onService(JSONObject d) throws JSONException {
        JSONArray ch = d.getJSONArray("ch");
        for (int i = 0; i < ch.length(); i++) {
            JSONObject c = ch.getJSONObject(i);
            service.put(c.getInt("c"), c.optBoolean("ok") ? c.getInt("v") : null);
        }
        boolean running = d.optBoolean("running");
        if (serviceWaiting && !running && d.optInt("seq") != serviceSeq) {
            serviceWaiting = false;
            if (d.optBoolean("err")) showNote(d.optString("status"));
            else if (serviceWrite) showNote("Service zurückgesetzt. " + CYCLE);
        }
        serviceStatus = serviceWaiting || running ? (serviceWrite ? "Speichert …" : "Liest …")
                : d.optBoolean("diagOff") ? "Diagnose ist aus"
                : d.optString("status").isEmpty() ? "Noch nicht gelesen" : d.optString("status");
    }

    private Faults faults(String key) {
        return faults.computeIfAbsent(key, k -> new Faults());
    }

    private JSONArray items() {
        JSONArray a = live == null ? null : live.optJSONArray("items");
        return a == null ? new JSONArray() : a;
    }

    // ---------- Listen ----------

    private static MediaItem item(String id, String title, String text, int flag) {
        return new MediaItem(new MediaDescriptionCompat.Builder()
                .setMediaId(id).setTitle(title).setSubtitle(text).build(), flag);
    }

    private static MediaItem folder(String id, String title, String text) {
        return item(id, title, text, MediaItem.FLAG_BROWSABLE);
    }

    private static MediaItem entry(String id, String title, String text) {
        return item(id, title, text, MediaItem.FLAG_PLAYABLE);
    }

    private static String signature(List<MediaItem> items) {
        StringBuilder sb = new StringBuilder();
        for (MediaItem i : items) {
            sb.append(i.getMediaId()).append(i.getDescription().getTitle()).append(i.getDescription().getSubtitle()).append('\n');
        }
        return sb.toString();
    }

    /** Bereits geöffnete Listen nur dann neu laden, wenn sich etwas geändert hat. */
    private void refreshLists() {
        for (Map.Entry<String, String> e : listed.entrySet()) {
            String now = signature(children(e.getKey()));
            if (now.equals(e.getValue())) continue;
            e.setValue(now);
            notifyChildrenChanged(e.getKey());
        }
    }

    private static String name(JSONObject it) {
        return (it.optInt("id") >= 10 ? "★ " : "") + it.optString("n");
    }

    List<MediaItem> children(String parent) {
        List<MediaItem> out = new ArrayList<>();
        if (parent.equals(ROOT)) {
            // Android Auto zeigt höchstens 4 Reiter
            out.add(folder("live", "Live", null));
            out.add(folder("cb", "Codeblock", null));
            out.add(folder("fault", "Fehler", null));
            out.add(folder("more", "Mehr", null));
        } else if (parent.equals("live")) {
            JSONArray items = items();
            out.add(entry("live/o/0", "Übersicht", "Alle Werte auf einen Blick"));
            for (int i = 0; i < items.length(); i++) {
                JSONObject it = items.optJSONObject(i);
                out.add(entry("live/v/" + it.optInt("id"), name(it), it.optString("u")));
            }
        } else if (parent.equals("cb")) {
            int coding = live == null ? 0 : live.optInt("coding");
            out.add(entry("cb/status", "Aktiv: " + codeblock(), codeblockStatus()));
            if (live != null && live.optBoolean("cbCycle")) {
                out.add(entry("cb/ack", "Verstanden", "Hinweis zum Zündungswechsel ausblenden"));
            } else if (coding == 2 || coding == 3) {
                int to = coding == 2 ? 3 : 2;
                out.add(folder("cb/to/" + to, "Auf " + LiveScreen.power(to) + " umschalten", "Codeblock " + to));
            }
        } else if (parent.startsWith("cb/to/")) {
            int to = number(parent);
            out.add(entry("cb/do/" + to, "Ja, auf " + LiveScreen.power(to) + " umschalten", "Wirkt nach dem nächsten Zündungswechsel"));
        } else if (parent.equals("fault")) {
            out.add(folder("fault/" + Ecus.ALL, Ecus.name(Ecus.ALL), faults(Ecus.ALL).status));
            for (String[] e : Ecus.LIST) out.add(folder("fault/" + e[0], Ecus.label(e[0]), faults(e[0]).status));
        } else if (parent.startsWith("fault/")) {
            String key = tail(parent);
            Faults f = faults(key);
            out.add(entry("fread/" + key, "Fehler lesen", f.status));
            for (int i = 0; i < f.list.size(); i++) {
                out.add(entry("fe/" + key + "/" + i, FaultScreen.title(f.list.get(i)), Ecus.name(f.ecus.get(i))));
            }
            if (!Ecus.ALL.equals(key)) out.add(folder("fask/" + key, "Fehler löschen", Ecus.name(key)));
        } else if (parent.startsWith("fask/")) {
            String key = tail(parent);
            out.add(entry("fclear/" + key, "Ja, Fehler löschen", Ecus.label(key)));
        } else if (parent.equals("more")) {
            out.add(folder("mwb", "Messwerte", "Messwerteblöcke 1–255"));
            out.add(folder("svc", "Service", "Service-Intervall im Kombiinstrument"));
        } else if (parent.equals("mwb")) {
            for (int b : COMMON) out.add(entry("mwb/" + b, "Block " + b, "Häufig benutzt"));
            for (int b = 1; b <= 255; b += BLOCKS) {
                out.add(folder("range/" + b, "Blöcke " + b + "–" + Math.min(255, b + BLOCKS - 1), null));
            }
        } else if (parent.startsWith("range/")) {
            int from = number(parent);
            for (int b = from; b <= Math.min(255, from + BLOCKS - 1); b++) out.add(entry("mwb/" + b, "Block " + b, null));
        } else if (parent.equals("svc")) {
            out.add(entry("svc/read", "Service-Daten lesen", serviceStatus));
            if (!service.isEmpty()) out.add(entry("svc/show", "Service-Daten anzeigen", serviceValue(2)));
            if (service.get(2) != null) out.add(folder("svc/ask", "Service zurücksetzen", "Kanal 2 auf 0 setzen"));
        } else if (parent.equals("svc/ask")) {
            out.add(entry("svc/do", "Ja, Service zurücksetzen", "Das Intervall beginnt neu"));
        }
        return out;
    }

    private String codeblock() {
        int coding = live == null ? 0 : live.optInt("coding");
        return coding == 2 || coding == 3 ? LiveScreen.power(coding) : coding == 0 ? "–" : "Codierung " + coding;
    }

    private String codeblockStatus() {
        if (!ready()) return Link.text(link.state());
        if (writing != 0) return "Schreibe …";
        if (live == null) return "Wird gelesen …";
        if (!live.optString("cbErr").isEmpty()) return live.optString("cbErr");
        if (live.optBoolean("cbCycle")) return "Geschrieben. " + CYCLE;
        if (!live.optBoolean("diag")) return "Diagnose ist aus";
        return live.optInt("coding") == 0 ? "Noch nicht gelesen" : "Bereit";
    }

    private String serviceValue(int channel) {
        if (!service.containsKey(channel)) return "Noch nicht gelesen";
        Integer v = service.get(channel);
        if (v == null) return "Nicht vorhanden";
        return channel == 2 ? (v == 0 ? "Nicht fällig" : "Service fällig") : ServiceScreen.text(channel, v);
    }

    // ---------- Bild ----------

    private void publish(String title, String text, List<Art.Cell> cells, String body) {
        String key = title + '\n' + text + '\n' + cells + '\n' + body;
        if (key.equals(drawn)) return;
        drawn = key;
        Bitmap art = cells != null ? Art.values(cells) : Art.text(title, body);
        shown = new MediaMetadataCompat.Builder()
                .putString(MediaMetadataCompat.METADATA_KEY_MEDIA_ID, current)
                .putString(MediaMetadataCompat.METADATA_KEY_TITLE, title)
                .putString(MediaMetadataCompat.METADATA_KEY_ARTIST, text)
                .putBitmap(MediaMetadataCompat.METADATA_KEY_ALBUM_ART, art)
                .build();
        session.setMetadata(shown);
    }

    private void publishText(String title, String body) {
        int line = body.indexOf('\n');
        publish(title, line < 0 ? body : body.substring(0, line), null, body);
    }

    private Art.Cell cell(JSONObject it) {
        int id = it.optInt("id");
        boolean valid = it.optInt("k") == 0 || live.optBoolean("connected");
        return new Art.Cell(name(it), id == 6 ? LiveScreen.power(live.optInt("coding")) : valid ? it.optString("v") : "-",
                id == 6 ? "" : it.optString("u"));
    }

    private void draw() {
        if (note != null && SystemClock.uptimeMillis() < noteUntil) {
            publishText("Hinweis", note);
        } else if (!ready()) {
            publishText("T4", Link.text(link.state()));
        } else if (current.startsWith("live/")) {
            drawLive();
        } else if (current.startsWith("cb/")) {
            publishText("Codeblock", "Aktiv: " + codeblock() + "\n\n" + codeblockStatus());
        } else if (current.startsWith("mwb/")) {
            drawBlock(number(current));
        } else if (current.startsWith("svc/")) {
            StringBuilder sb = new StringBuilder(serviceStatus);
            for (String[] n : SERVICE_NAMES) {
                int channel = Integer.parseInt(n[0]);
                if (service.get(channel) != null) sb.append('\n').append(n[1]).append(": ").append(serviceValue(channel));
            }
            publishText("Service", sb.toString());
        } else {
            drawFaults();
        }
    }

    private void drawLive() {
        JSONArray items = items();
        if (items.length() == 0) {
            publishText("Live", "Wird gelesen …");
            return;
        }
        if (current.startsWith("live/v/")) {
            for (int i = 0; i < items.length(); i++) {
                if (items.optJSONObject(i).optInt("id") != number(current)) continue;
                Art.Cell c = cell(items.optJSONObject(i));
                publish((c.value + " " + c.unit).trim(), c.name, Collections.singletonList(c), null);
                return;
            }
            current = "live/o/0";   // wurde inzwischen ausgeblendet
        }
        int from = number(current) * PER_PAGE;
        if (from >= items.length()) {
            current = "live/o/0";
            from = 0;
        }
        List<Art.Cell> cells = new ArrayList<>();
        for (int i = from; i < Math.min(items.length(), from + PER_PAGE); i++) cells.add(cell(items.optJSONObject(i)));
        publish("Live", live.optBoolean("cbCycle") ? "Bitte Zündungswechsel durchführen"
                : !live.optBoolean("diag") ? "Diagnose ist aus"
                : live.optBoolean("connected") ? "Übersicht" : "Motorsteuergerät nicht verbunden", cells, null);
    }

    private void drawBlock(int group) {
        String title = "Block " + group;
        JSONArray fields = mwb == null || mwb.optInt("dataGroup") != group ? null : mwb.optJSONArray("fields");
        if (fields == null || fields.length() == 0) {
            boolean mine = mwb != null && mwb.optInt("group") == group;
            publishText(title, mine && mwb.optBoolean("error") ? "Block nicht vorhanden"
                    : mine && !mwb.optBoolean("connected") ? "Motorsteuergerät nicht verbunden" : "Wird gelesen …");
            return;
        }
        List<Art.Cell> cells = new ArrayList<>();
        for (int i = 0; i < Math.min(PER_PAGE, fields.length()); i++) {
            JSONObject f = fields.optJSONObject(i);
            String name = f.optString("n");
            cells.add(new Art.Cell(name.isEmpty() ? "Feld " + (i + 1) : name, f.optString("v"), f.optString("u")));
        }
        publish(title, mwb.optString("title"), cells, null);
    }

    private void drawFaults() {
        String[] id = current.split("/");
        Faults f = faults(id[1]);
        int index = id[0].equals("fe") ? Integer.parseInt(id[2]) : -1;
        if (index >= 0 && index < f.list.size()) {
            JSONObject e = f.list.get(index);
            StringBuilder sb = new StringBuilder();
            if (e.optBoolean("known")) sb.append(e.optString("title")).append('\n');
            sb.append(e.optString("text")).append(e.optBoolean("sporadic") ? " (sporadisch)" : " (statisch)");
            if (e.optBoolean("known")) {
                sb.append("\nUrsache: ").append(e.optString("cause"));
                sb.append("\nAuswirkung: ").append(e.optString("effect"));
            }
            publishText(e.optString("code") + " · " + Ecus.name(f.ecus.get(index)), sb.toString());
            return;
        }
        StringBuilder sb = new StringBuilder(scan >= 0
                ? "Liest " + Ecus.label(Ecus.LIST[scan][0]) + " (" + (scan + 1) + " von " + Ecus.LIST.length + ")" : f.status);
        for (JSONObject e : f.list) sb.append('\n').append(FaultScreen.title(e));
        publishText(Ecus.name(id[1]), sb.toString());
    }
}
