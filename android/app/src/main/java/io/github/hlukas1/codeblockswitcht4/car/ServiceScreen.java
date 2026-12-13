package io.github.hlukas1.codeblockswitcht4.car;

import androidx.annotation.NonNull;
import androidx.car.app.CarContext;
import androidx.car.app.model.Action;
import androidx.car.app.model.ItemList;
import androidx.car.app.model.ListTemplate;
import androidx.car.app.model.Row;
import androidx.car.app.model.Template;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.NumberFormat;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** Service-Intervall im Kombiinstrument (Adresse 17), Kanäle wie in WebPages.h. */
final class ServiceScreen extends T4Screen {

    private static final String CHANNELS = "2,40,41,42,43,44,45";
    private static final int[] SUGGESTED = {2, 40, 41, 43, 44, 45};

    /** Gelesene Werte; null = Kanal nicht vorhanden. Gemeinsam für beide Seiten. */
    private final Map<Integer, Integer> values;
    private final boolean limits;

    private JSONObject data;
    private int seq = -1;
    private Integer waiting;   // 0 = lesen, > 0 = Kanal geschrieben, < 0 = einzelner Kanal

    ServiceScreen(CarContext context) {
        this(context, false, new HashMap<>());
    }

    private ServiceScreen(CarContext context, boolean limits, Map<Integer, Integer> values) {
        super(context);
        this.limits = limits;
        this.values = values;
    }

    @Override
    String pollUrl() {
        return "/api/adapt";
    }

    @Override
    long pollDelay() {
        return waiting != null ? 400 : 1500;
    }

    @Override
    void onData(JSONObject d) throws JSONException {
        data = d;
        JSONArray ch = d.getJSONArray("ch");
        for (int i = 0; i < ch.length(); i++) {
            JSONObject c = ch.getJSONObject(i);
            values.put(c.getInt("c"), c.optBoolean("ok") ? c.getInt("v") : null);
        }

        int now = d.optInt("seq");
        if (waiting != null && !d.optBoolean("running") && seq >= 0 && now != seq) {
            int done = waiting;
            waiting = null;
            if (d.optBoolean("err")) toast(d.optString("status"));
            else if (done > 0) toast("Gespeichert. Bitte Zündung aus- und wieder einschalten.");
            else if (done < 0) {
                Integer v = values.get(-done);
                toast(v == null ? "Kanal " + -done + " gibt es nicht" : "Kanal " + -done + ": " + v);
            }
        }
        seq = now;
    }

    private void read(String channels, int kind) {
        waiting = kind;
        post("/api/adapt/read?ch=" + channels);
    }

    private void write(int channel, int value) {
        waiting = channel;
        post("/api/adapt/write?ch=" + channel + "&v=" + value);
    }

    private void post(String url) {
        invalidate();
        link.request("POST", url, (status, body) -> {
            if (status != 202) {
                waiting = null;
                toast(status == 0 ? "Gerät nicht erreichbar" : status == 409 ? "Gerät ist gerade beschäftigt" : "Abgelehnt");
            }
            poll();
        });
    }

    private String status() {
        if (!ready()) return linkText();
        if (waiting != null && waiting > 0) return "Speichert …";
        if (waiting != null || data != null && data.optBoolean("running")) return "Liest …";
        if (data == null) return "Wird geladen …";
        if (data.optBoolean("diagOff")) return "Diagnose ist aus";
        String s = data.optString("status");
        return s.isEmpty() ? "Noch nicht gelesen" : s;
    }

    @NonNull
    @Override
    public Template onGetTemplate() {
        ItemList.Builder list = new ItemList.Builder();
        if (limits) {
            list.addItem(value(42, "Mindeststrecke bis Service", 50, 1, 5));
            list.addItem(value(43, "Höchststrecke bis Service", 50, 1, 5));
            list.addItem(value(44, "Höchstzeit bis Service", 730, 1, 10, 100));
            list.addItem(value(45, "Ölqualität / Intervallart", 9, 1));
            list.addItem(row("Status", status(), null));
        } else {
            String due = !values.containsKey(2) ? "–" : values.get(2) == null ? "Kanal 2 nicht vorhanden"
                    : values.get(2) == 0 ? "Nicht fällig" : "Service fällig, zum Zurücksetzen antippen";
            list.addItem(row("Service-Anzeige", due, this::reset));
            list.addItem(row("Service-Daten lesen", status(), () -> read(CHANNELS, 0)));
            list.addItem(value(40, "Strecke seit letztem Service", 400, 1, 10, 100));
            list.addItem(value(41, "Zeit seit letztem Service", 730, 1, 10, 100));
            list.addItem(new Row.Builder().setTitle("Intervall").addText("Strecke, Zeit und Ölqualität").setBrowsable(true)
                    .setOnClickListener(() -> open(new ServiceScreen(getCarContext(), true, values))).build());
            list.addItem(row("Kanal lesen", "Beliebigen Kanal 1–99 anzeigen",
                    () -> open(new NumberInput(getCarContext(), "Kanal 1–99", "Kanal", 99, SUGGESTED,
                            n -> read(String.valueOf(n), -n)))));
        }
        return new ListTemplate.Builder().setTitle(limits ? "Intervall" : "Service")
                .setHeaderAction(Action.BACK).setSingleList(list.build()).build();
    }

    private void reset() {
        if (values.get(2) == null) {
            toast("Bitte zuerst die Service-Daten lesen");
            return;
        }
        open(new ConfirmScreen(getCarContext(), "Service zurücksetzen",
                "Kanal 2 wird auf 0 gesetzt. Die Service-Meldung verschwindet und das Intervall beginnt neu.",
                () -> write(2, 0)));
    }

    static String text(int channel, int v) {
        NumberFormat nf = NumberFormat.getIntegerInstance(Locale.GERMANY);
        switch (channel) {
            case 40:
                return nf.format(v * 100L) + " km";
            case 42:
            case 43:
                return nf.format(v * 1000L) + " km";
            case 45:
                return v == 1 ? "1 · festes Intervall" : v == 2 ? "2 · flexibel (LongLife)" : String.valueOf(v);
            default:
                return v + " Tage";
        }
    }

    private Row value(int channel, String title, int max, int... steps) {
        boolean read = values.containsKey(channel);
        Integer v = values.get(channel);
        String text = !read ? "Noch nicht gelesen" : v == null ? "Nicht vorhanden" : text(channel, v);
        return row(title, text, () -> {
            if (v == null) {
                toast(read ? "In diesem Kombiinstrument nicht vorhanden" : "Bitte zuerst die Service-Daten lesen");
                return;
            }
            open(new ValueEditor(getCarContext(), title, "Kanal " + channel + ", gespeichert: " + text(channel, v),
                    v, 0, max, steps, n -> text(channel, n), n -> write(channel, n)));
        });
    }
}
