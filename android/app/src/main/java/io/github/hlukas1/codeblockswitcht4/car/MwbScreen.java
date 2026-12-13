package io.github.hlukas1.codeblockswitcht4.car;

import androidx.annotation.NonNull;
import androidx.car.app.CarContext;
import androidx.car.app.model.Action;
import androidx.car.app.model.ActionStrip;
import androidx.car.app.model.ItemList;
import androidx.car.app.model.ListTemplate;
import androidx.car.app.model.Template;

import org.json.JSONArray;
import org.json.JSONObject;

import io.github.hlukas1.codeblockswitcht4.R;

/** Messwerteblöcke 1–255; ein Feld antippen legt es als eigenen Messwert aufs OLED. */
final class MwbScreen extends T4Screen {

    private static final int[] COMMON = {1, 3, 6, 10, 11, 15};

    private static int group = 1;   // bleibt beim erneuten Öffnen erhalten
    private JSONObject data;

    MwbScreen(CarContext context) {
        super(context);
    }

    @Override
    String pollUrl() {
        return "/api/mwb?group=" + group;
    }

    @Override
    long pollDelay() {
        return 700;
    }

    @Override
    void onData(JSONObject d) {
        data = d;
    }

    private void go(int next) {
        group = Math.max(1, Math.min(255, next));
        data = null;
        poll();
        invalidate();
    }

    @NonNull
    @Override
    public Template onGetTemplate() {
        boolean fresh = data != null && data.optInt("dataGroup") == group;
        JSONArray fields = fresh ? data.optJSONArray("fields") : null;

        String info = data == null ? "" : data.optString("title");
        String status = !ready() ? linkText()
                : data == null ? "Wird gelesen …"
                : data.optBoolean("error") ? "Block nicht vorhanden"
                : !data.optBoolean("connected") ? "Steuergerät nicht verbunden"
                : !fresh ? "Wird gelesen …" : info;

        ItemList.Builder list = new ItemList.Builder().addItem(row("Block",
                group + (status.isEmpty() ? "" : " · " + status),
                () -> open(new NumberInput(getCarContext(), "Block 1–255", "Block", 255, COMMON, this::go))));

        for (int i = 0; i < 4; i++) {
            JSONObject f = fields == null ? null : fields.optJSONObject(i);
            if (f == null || !ready()) {
                list.addItem(row("Feld " + (i + 1), "–", null));
                continue;
            }
            String name = f.optString("n");
            String value = f.optString("v").replace('.', ',') + " " + f.optString("u");
            int field = i + 1;
            list.addItem(row("Feld " + field, (name.isEmpty() ? "" : name + ": ") + value.trim(),
                    () -> add(group, field, name, f.optString("u"))));
        }

        return new ListTemplate.Builder().setTitle("Messwerte").setHeaderAction(Action.BACK)
                .setActionStrip(new ActionStrip.Builder()
                        .addAction(iconAction(R.drawable.ic_minus, () -> go(group - 1)))
                        .addAction(iconAction(R.drawable.ic_plus, () -> go(group + 1)))
                        .build())
                .setSingleList(list.build()).build();
    }

    private void add(int g, int f, String name, String unit) {
        String title = name.isEmpty() ? "MWB " + g + " Feld " + f : name;
        open(new ConfirmScreen(getCarContext(), "Eigener Messwert", "„" + title + "“ als eigenen Messwert aufs OLED legen?",
                () -> send("/api/oled/custom?g=" + g + "&f=" + f + "&title=" + enc(title) + "&unit=" + enc(unit),
                        d -> toast("Liegt jetzt auf dem OLED"))));
    }
}
