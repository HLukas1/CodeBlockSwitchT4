package io.github.hlukas1.codeblockswitcht4;

import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * Simuliertes Gerät zum Ausprobieren ohne Auto, nur in der Debug-App:
 * adb shell am start -n io.github.hlukas1.codeblockswitcht4/.MainActivity --ez demo true
 */
public final class DemoLink extends Link {

    private final Handler main = new Handler(Looper.getMainLooper());
    private final List<Integer> screens = new ArrayList<>(Arrays.asList(0, 2, 3, 4, 6, 10, 11));
    private final JSONObject[] custom = new JSONObject[8];
    private final String[] units = {"V", "U/min", "mBar", "L/100km", "AVG L/100", "mg/Hub"};
    private final int[] adapt = {1, 152, 340, 15, 15, 365, 1};
    private int coding = 2;
    private boolean cycle;
    private boolean cleared;
    private String faultAddress = "01";
    private boolean faultsValid;
    private long busyUntil;
    private int adaptSeq;
    private boolean adaptPending;
    private final JSONArray adaptRead = new JSONArray();
    private int lp = 3000, dp = 5000;
    private double vo = 0, sp = -1.5;

    public DemoLink() {
        for (int i = 0; i < custom.length; i++) custom[i] = custom(0, 0, "", "");
        custom[0] = custom(1, 1, "Drehzahl", "U/min");
        custom[1] = custom(7, 4, "Kühlmitteltemperatur", "C");
        setState(State.READY);
    }

    @Override
    public boolean hasDevice() {
        return true;
    }

    @Override
    public void acquire(Object holder, boolean canPair) {
    }

    @Override
    public void release(Object holder) {
    }

    @Override
    public void retry() {
    }

    @Override
    public void request(String method, String url, Reply reply) {
        main.postDelayed(() -> {
            try {
                Uri u = Uri.parse("demo://t4" + url);
                JSONObject out = handle(u.getPath(), u);
                int status = out.has("_status") ? (int) out.remove("_status") : 200;
                reply.onReply(status, out.toString());
            } catch (JSONException e) {
                reply.onReply(500, "{}");
            }
        }, 40);
    }

    private boolean busy() {
        return SystemClock.uptimeMillis() < busyUntil;
    }

    private void work() {
        busyUntil = SystemClock.uptimeMillis() + 1200;
    }

    private static int num(Uri u, String key) {
        String v = u.getQueryParameter(key);
        return v == null ? 0 : Integer.parseInt(v);
    }

    private static JSONObject custom(int g, int f, String title, String unit) {
        try {
            return new JSONObject().put("g", g).put("f", f).put("title", title).put("unit", unit);
        } catch (JSONException e) {
            throw new IllegalStateException(e);
        }
    }

    private static JSONObject ok() throws JSONException {
        return new JSONObject().put("ok", true);
    }

    private JSONObject handle(String path, Uri u) throws JSONException {
        switch (path) {
            case "/api/live":
                return live();
            case "/api/codeblock":
                coding = num(u, "to");
                cycle = true;
                return ok();
            case "/api/codeblock/ack":
                cycle = false;
                return ok();
            case "/api/mwb":
                return mwb(num(u, "group"));
            case "/api/faults/read":
            case "/api/faults/clear":
                faultAddress = u.getQueryParameter("addr");
                faultsValid = true;
                cleared |= path.endsWith("clear");
                work();
                return new JSONObject().put("accepted", true).put("_status", 202);
            case "/api/faults":
                return faults();
            case "/api/oled":
                return new JSONObject().put("list", new JSONArray(screens))
                        .put("custom", new JSONArray(Arrays.asList(custom)))
                        .put("units", new JSONArray(Arrays.asList(units)));
            case "/api/oled/save":
                screens.clear();
                for (String s : u.getQueryParameter("list").split(",")) screens.add(Integer.parseInt(s));
                return ok();
            case "/api/oled/custom":
                for (int i = 0; i < custom.length; i++) {
                    if (custom[i].getInt("g") != 0) continue;
                    custom[i] = custom(num(u, "g"), num(u, "f"), u.getQueryParameter("title"), u.getQueryParameter("unit"));
                    screens.add(10 + i);
                    return ok();
                }
                return new JSONObject().put("ok", false).put("msg", "Alle 8 Plätze belegt.").put("_status", 409);
            case "/api/oled/delete":
                custom[num(u, "slot")] = custom(0, 0, "", "");
                screens.remove(Integer.valueOf(10 + num(u, "slot")));
                return ok();
            case "/api/oled/unit":
                int id = num(u, "id");
                String n = u.getQueryParameter("n");
                if (id >= 10) custom[id - 10].put("unit", n);
                else units[id] = n;
                return ok().put("n", n);
            case "/api/settings":
                return new JSONObject().put("lp", lp).put("dp", dp).put("vo", vo).put("sp", sp).put("volt", 13.84 + vo)
                        .put("bauds", new JSONObject().put("01", 9600).put("17", 10400))
                        .put("def", new JSONObject().put("lp", 3000).put("dp", 5000).put("vo", 0).put("sp", 0));
            case "/api/settings/save":
                int newLp = num(u, "lp"), newDp = num(u, "dp");
                if (newDp < newLp + 1000) {
                    return new JSONObject().put("ok", false).put("_status", 400)
                            .put("msg", "Diagnose-Druck muss mind. 1 s länger sein als der lange Druck");
                }
                lp = newLp;
                dp = newDp;
                vo = Double.parseDouble(u.getQueryParameter("vo"));
                sp = Double.parseDouble(u.getQueryParameter("sp"));
                return ok();
            case "/api/adapt":
                return adapt();
            case "/api/adapt/read":
                for (String c : u.getQueryParameter("ch").split(",")) read(Integer.parseInt(c));
                adaptPending = true;
                work();
                return new JSONObject().put("accepted", true).put("_status", 202);
            case "/api/adapt/write":
                int ch = num(u, "ch");
                adapt[ch == 2 ? 0 : ch - 39] = num(u, "v");
                read(ch);
                adaptPending = true;
                work();
                return new JSONObject().put("accepted", true).put("_status", 202);
            default:
                return new JSONObject().put("_status", 404);
        }
    }

    private void read(int c) throws JSONException {
        boolean known = c == 2 || c >= 40 && c <= 45;
        JSONObject e = new JSONObject().put("c", c).put("ok", known).put("v", known ? adapt[c == 2 ? 0 : c - 39] : 0);
        for (int i = 0; i < adaptRead.length(); i++) {
            if (adaptRead.getJSONObject(i).getInt("c") == c) {
                adaptRead.put(i, e);
                return;
            }
        }
        adaptRead.put(e);
    }

    private JSONObject adapt() throws JSONException {
        if (adaptPending && !busy()) {
            adaptPending = false;
            adaptSeq++;
        }
        return new JSONObject().put("running", busy()).put("seq", adaptSeq).put("err", false).put("diagOff", false)
                .put("status", adaptSeq == 0 ? "" : "Fertig").put("ident", "7D0920800 KOMBI")
                .put("ch", adaptSeq == 0 ? new JSONArray() : adaptRead);
    }

    private JSONObject live() throws JSONException {
        double t = SystemClock.uptimeMillis() / 1000.0;
        String[] names = {"Spannung", "", "Ladedruck", "Verbrauch", "Durchschnitt", "", "Codeblock"};
        JSONArray items = new JSONArray();
        for (int id : screens) {
            String n = id >= 10 ? custom[id - 10].getString("title") : names[id];
            String unit = id >= 10 ? custom[id - 10].getString("unit") : id == 6 ? "" : units[id];
            String v = "";
            if (id == 0) v = String.format(Locale.US, "%.1f", 13.8 + 0.1 * Math.sin(t));
            else if (id == 2) v = String.valueOf(Math.round(420 + 380 * Math.sin(t / 3)));
            else if (id == 3) v = String.format(Locale.US, "%.1f", 7.4 + 2 * Math.sin(t / 4));
            else if (id == 4) v = "7.8";
            else if (id >= 10) v = custom[id - 10].getInt("g") == 1 ? String.valueOf(Math.round(1850 + 300 * Math.sin(t / 2))) : "88";
            items.put(new JSONObject().put("id", id).put("n", n).put("u", unit).put("v", v).put("k", id == 2 || id == 3 || id >= 10 ? 1 : 0));
        }
        return new JSONObject().put("connected", true).put("diag", true).put("cb", false).put("cur", screens.get(0))
                .put("coding", coding).put("cbCycle", cycle).put("cbErr", "").put("items", items);
    }

    private JSONObject mwb(int g) throws JSONException {
        String[] names = {"Drehzahl", "Einspritzmenge", "Sollspannung", "Kühlmitteltemperatur"};
        String[] unit = {"U/min", "mg/Hub", "V", "C"};
        String[] val = {"903.00", "4.20", "1.54", "88.00"};
        JSONArray fields = new JSONArray();
        for (int i = 0; i < 4; i++) {
            fields.put(new JSONObject().put("k", i + 1).put("a", 10).put("b", 20).put("v", val[i]).put("u", unit[i]).put("n", g == 1 ? names[i] : ""));
        }
        return new JSONObject().put("connected", true).put("addr", "01").put("dataAddr", "01").put("ident", "074906018C")
                .put("group", g).put("dataGroup", g).put("error", false).put("title", g == 1 ? "Einspritzmenge" : "").put("cond", "").put("fields", fields);
    }

    private JSONObject faults() throws JSONException {
        JSONArray list = new JSONArray();
        if (faultsValid && !cleared && "01".equals(faultAddress)) {
            for (int i = 0; i < 6; i++) {
                list.put(new JSONObject().put("code", "0055" + i).put("hex", "022D").put("typeHex", "1E").put("sporadic", i % 2 == 1)
                        .put("text", "Unterbrechung / Kurzschluss nach Plus").put("known", i != 5).put("obd", "P010" + i)
                        .put("title", "Luftmassenmesser G70").put("cause", "Stecker, Leitung oder Sensor defekt").put("effect", "Weniger Leistung, Schwarzrauch"));
            }
        }
        return new JSONObject().put("running", busy()).put("fw", "Demo").put("addr", faultAddress).put("ident", "074906018C")
                .put("valid", faultsValid).put("error", false).put("faults", list)
                .put("status", busy() ? "Fehlerspeicher wird gelesen..." : !faultsValid ? "Noch nicht gelesen"
                        : list.length() == 0 ? "Kein Fehler erkannt" : list.length() + " Fehler gelesen");
    }
}
