package io.github.hlukas1.codeblockswitcht4.car;

import android.net.Uri;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.car.app.CarContext;
import androidx.car.app.CarToast;
import androidx.car.app.Screen;
import androidx.car.app.model.Action;
import androidx.car.app.model.CarIcon;
import androidx.car.app.model.OnClickListener;
import androidx.car.app.model.Row;
import androidx.core.graphics.drawable.IconCompat;
import androidx.lifecycle.DefaultLifecycleObserver;
import androidx.lifecycle.LifecycleOwner;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.function.Consumer;

import io.github.hlukas1.codeblockswitcht4.Link;

/**
 * Basis aller Auto-Bildschirme: fragt regelmäßig das Gerät ab und zeichnet neu.
 *
 * Android Auto erlaubt höchstens 5 Schritte hintereinander. Als Schritt zählt auch
 * ein Neuzeichnen, bei dem sich Titel oder Zeilentitel ändern. Deshalb bleiben in
 * allen Listen Titel und Zeilenzahl gleich, nur der Text darunter ändert sich.
 */
abstract class T4Screen extends Screen implements Link.Listener {

    static final int MAX_ROWS = 6;   // so viele Zeilen erlaubt jedes Auto

    final Link link;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean active;
    private int round;

    T4Screen(CarContext context) {
        super(context);
        link = Link.get(context);
        getLifecycle().addObserver(new DefaultLifecycleObserver() {
            @Override
            public void onStart(@NonNull LifecycleOwner owner) {
                active = true;
                link.addListener(T4Screen.this);
                poll();
            }

            @Override
            public void onStop(@NonNull LifecycleOwner owner) {
                active = false;
                round++;
                link.removeListener(T4Screen.this);
                handler.removeCallbacksAndMessages(null);
            }
        });
    }

    /** Adresse für die laufende Abfrage oder null, wenn nichts abgefragt wird. */
    @Nullable
    abstract String pollUrl();

    /** Neue Daten übernehmen. */
    void onData(JSONObject data) throws JSONException {
    }

    long pollDelay() {
        return 1000;
    }

    /** Sofort neu abfragen, eine noch laufende Antwort wird verworfen. */
    final void poll() {
        handler.removeCallbacksAndMessages(null);
        int mine = ++round;
        String url = pollUrl();
        if (!active || url == null) return;
        link.request("GET", url, (status, body) -> {
            if (!active || mine != round) return;
            if (status == 200) {
                try {
                    onData(new JSONObject(body));
                } catch (JSONException e) {
                    // unvollständige Antwort: alte Werte behalten
                }
            }
            invalidate();
            handler.postDelayed(this::poll, pollDelay());
        });
    }

    /** Befehl senden; done bekommt bei Erfolg die Antwort, sonst erscheint die Meldung. */
    final void send(String url, Consumer<JSONObject> done) {
        link.request("POST", url, (status, body) -> {
            JSONObject d = new JSONObject();
            try {
                d = new JSONObject(body);
            } catch (JSONException e) {
                // leere Antwort, wird unten über den Status gemeldet
            }
            if (status >= 200 && status < 300) {
                done.accept(d);
            } else if (status == 0) {
                toast("Gerät nicht erreichbar");
            } else {
                toast(d.optString("msg", d.optString("error", status == 409 ? "Gerät ist beschäftigt" : "Abgelehnt")));
            }
            if (active) poll();
        });
    }

    @Override
    public void onLinkState(Link.State state) {
        if (state == Link.State.READY) poll();
        invalidate();
    }

    final boolean ready() {
        return link.state() == Link.State.READY;
    }

    /** Text für die Statuszeile, solange keine Verbindung besteht. */
    final String linkText() {
        return Link.text(link.state());
    }

    final void toast(String text) {
        CarToast.makeText(getCarContext(), text, CarToast.LENGTH_LONG).show();
    }

    final void open(Screen screen) {
        getScreenManager().push(screen);
    }

    final CarIcon icon(@DrawableRes int res) {
        return new CarIcon.Builder(IconCompat.createWithResource(getCarContext(), res)).build();
    }

    final Action iconAction(@DrawableRes int res, OnClickListener click) {
        return new Action.Builder().setIcon(icon(res)).setOnClickListener(click).build();
    }

    static Action textAction(String title, OnClickListener click) {
        return new Action.Builder().setTitle(title).setOnClickListener(click).build();
    }

    static Row row(String title, String text, @Nullable OnClickListener click) {
        Row.Builder b = new Row.Builder().setTitle(title).addText(text.isEmpty() ? "–" : text);
        if (click != null) b.setOnClickListener(click);
        return b.build();
    }

    static String enc(String s) {
        return Uri.encode(s);
    }
}
