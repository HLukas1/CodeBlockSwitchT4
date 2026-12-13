package io.github.hlukas1.codeblockswitcht4.car;

import androidx.annotation.NonNull;
import androidx.car.app.CarContext;
import androidx.car.app.Screen;
import androidx.car.app.model.Action;
import androidx.car.app.model.ActionStrip;
import androidx.car.app.model.ItemList;
import androidx.car.app.model.ListTemplate;
import androidx.car.app.model.MessageTemplate;
import androidx.car.app.model.Row;
import androidx.car.app.model.Template;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import io.github.hlukas1.codeblockswitcht4.R;

/** Fehlerspeicher eines oder aller Steuergeräte lesen und löschen. */
final class FaultScreen extends T4Screen {

    private static final int PER_PAGE = 4;

    private static final class Entry {
        final String ecu;
        final JSONObject fault;

        Entry(String ecu, JSONObject fault) {
            this.ecu = ecu;
            this.fault = fault;
        }
    }

    static String ecu = "01";   // bleibt beim erneuten Öffnen erhalten
    private final List<Entry> entries = new ArrayList<>();
    private String status = "";
    private boolean running;
    private int page;

    // "Alle Steuergeräte": nacheinander lesen
    private int scan = -1;
    private boolean scanStarted;
    private int unreachable;

    FaultScreen(CarContext context) {
        super(context);
    }

    private String address() {
        if (!Ecus.ALL.equals(ecu)) return ecu;
        return scan >= 0 ? Ecus.LIST[scan][0] : null;
    }

    @Override
    String pollUrl() {
        String a = address();
        return a == null ? null : "/api/faults?addr=" + a;
    }

    @Override
    long pollDelay() {
        return 700;
    }

    @Override
    void onData(JSONObject d) throws JSONException {
        running = d.optBoolean("running");
        boolean mine = d.optString("addr").equals(address());

        if (scan >= 0) {
            onScanData(d, mine);
            return;
        }
        status = mine || running ? d.optString("status") : "Noch nicht gelesen";
        entries.clear();
        if (mine && !running) collect(d, ecu);
        if (page * PER_PAGE >= entries.size()) page = 0;
    }

    private void collect(JSONObject d, String address) throws JSONException {
        JSONArray faults = d.getJSONArray("faults");
        for (int i = 0; i < faults.length(); i++) entries.add(new Entry(address, faults.getJSONObject(i)));
    }

    private void onScanData(JSONObject d, boolean mine) throws JSONException {
        if (running) return;
        if (!scanStarted) {
            scanStarted = true;
            link.request("POST", "/api/faults/read?addr=" + address(), (code, body) -> {
                if (code != 202) scanStarted = false;   // beschäftigt: gleich nochmal
            });
            return;
        }
        if (!mine) return;   // Auftrag ist noch nicht dran

        if (d.optBoolean("valid")) collect(d, address());
        else unreachable++;
        scanStarted = false;
        scan++;
        if (scan == Ecus.LIST.length) {
            scan = -1;
            status = entries.size() + " Fehler" + (unreachable > 0 ? ", " + unreachable + " nicht erreichbar" : "");
        }
    }

    private void read() {
        page = 0;
        if (Ecus.ALL.equals(ecu)) {
            if (scan >= 0) return;
            entries.clear();
            unreachable = 0;
            scanStarted = false;
            scan = 0;
            poll();
            invalidate();
        } else {
            send("/api/faults/read?addr=" + ecu, d -> {
            });
        }
    }

    private void choose(String address) {
        ecu = address;
        scan = -1;
        page = 0;
        entries.clear();
        status = "";
        running = false;
    }

    @NonNull
    @Override
    public Template onGetTemplate() {
        boolean all = Ecus.ALL.equals(ecu);
        String text = !ready() ? linkText()
                : scan >= 0 ? "Liest " + Ecus.label(address()) + " (" + (scan + 1) + " von " + Ecus.LIST.length + ")"
                : status.isEmpty() ? (all ? "Noch nicht gelesen" : "Wird geladen …") : status;
        if (entries.size() > PER_PAGE) {
            text += " · Seite " + (page + 1) + " von " + ((entries.size() + PER_PAGE - 1) / PER_PAGE);
        }

        ItemList.Builder list = new ItemList.Builder()
                .addItem(row("Steuergerät", Ecus.label(ecu), () -> open(new EcuPicker(getCarContext(), this::choose))))
                .addItem(row("Fehler lesen", text, this::read));
        for (int i = 0; i < PER_PAGE; i++) {
            int index = page * PER_PAGE + i;
            if (index >= entries.size()) {
                list.addItem(row("Eintrag", "–", null));
                continue;
            }
            Entry e = entries.get(index);
            list.addItem(row("Eintrag", (all ? e.ecu + " · " : "") + title(e.fault),
                    () -> open(new Detail(getCarContext(), e.fault))));
        }

        ActionStrip strip = new ActionStrip.Builder()
                .addAction(iconAction(R.drawable.ic_delete, this::clear))
                .addAction(iconAction(R.drawable.ic_next, () -> {
                    page = (page + 1) * PER_PAGE < entries.size() ? page + 1 : 0;
                    invalidate();
                }))
                .build();
        return new ListTemplate.Builder().setTitle("Fehler").setHeaderAction(Action.BACK)
                .setActionStrip(strip).setSingleList(list.build()).build();
    }

    static String title(JSONObject f) {
        String code = f.optString("code");
        return f.optBoolean("known") ? code + " · " + f.optString("title") : code + " · " + f.optString("text");
    }

    private void clear() {
        if (Ecus.ALL.equals(ecu)) {
            toast("Zum Löschen ein einzelnes Steuergerät wählen");
            return;
        }
        String address = ecu;
        open(new ConfirmScreen(getCarContext(), "Fehler löschen",
                "Fehlerspeicher von " + Ecus.name(address) + " wirklich löschen?",
                () -> send("/api/faults/clear?addr=" + address, d -> {
                })));
    }

    /** Klartext, Ursache und Auswirkung eines Fehlers. */
    static final class Detail extends Screen {

        private final JSONObject fault;

        Detail(CarContext context, JSONObject fault) {
            super(context);
            this.fault = fault;
        }

        @NonNull
        @Override
        public Template onGetTemplate() {
            StringBuilder sb = new StringBuilder();
            if (fault.optBoolean("known")) sb.append(fault.optString("title")).append('\n');
            sb.append(fault.optString("text")).append(fault.optBoolean("sporadic") ? " (sporadisch)" : " (statisch)");
            if (fault.optBoolean("known")) {
                sb.append("\nUrsache: ").append(fault.optString("cause"));
                sb.append("\nAuswirkung: ").append(fault.optString("effect"));
            }
            String obd = fault.optString("obd");
            return new MessageTemplate.Builder(sb.toString())
                    .setTitle(fault.optString("code") + (obd.isEmpty() ? "" : " · " + obd))
                    .setHeaderAction(Action.BACK)
                    .addAction(T4Screen.textAction("Zurück", this::finish))
                    .build();
        }
    }

    static final class EcuPicker extends Screen {

        private final java.util.function.Consumer<String> done;

        EcuPicker(CarContext context, java.util.function.Consumer<String> done) {
            super(context);
            this.done = done;
        }

        private void choose(String address) {
            done.accept(address);
            finish();
        }

        @NonNull
        @Override
        public Template onGetTemplate() {
            ItemList.Builder list = new ItemList.Builder();
            for (String[] e : Ecus.LIST) {
                list.addItem(new Row.Builder().setTitle(e[0] + " · " + e[1]).setOnClickListener(() -> choose(e[0])).build());
            }
            return new ListTemplate.Builder().setTitle("Steuergerät").setHeaderAction(Action.BACK)
                    .setActionStrip(new ActionStrip.Builder()
                            .addAction(T4Screen.textAction("Alle", () -> choose(Ecus.ALL))).build())
                    .setSingleList(list.build()).build();
        }
    }
}
