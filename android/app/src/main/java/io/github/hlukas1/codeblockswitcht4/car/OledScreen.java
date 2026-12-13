package io.github.hlukas1.codeblockswitcht4.car;

import androidx.annotation.NonNull;
import androidx.car.app.CarContext;
import androidx.car.app.Screen;
import androidx.car.app.model.Action;
import androidx.car.app.model.ActionStrip;
import androidx.car.app.model.ItemList;
import androidx.car.app.model.ListTemplate;
import androidx.car.app.model.Pane;
import androidx.car.app.model.PaneTemplate;
import androidx.car.app.model.SearchTemplate;
import androidx.car.app.model.Template;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import io.github.hlukas1.codeblockswitcht4.R;

/** Reihenfolge, Bezeichnungen und eigene Messwerte. Änderungen werden sofort gespeichert. */
final class OledScreen extends T4Screen {

    private static final int[] BASE = {0, 2, 3, 4, 6};
    private static final int MAX_SCREENS = 13;

    private JSONObject data;
    private final List<Integer> shown = new ArrayList<>();
    private int page;

    OledScreen(CarContext context) {
        super(context);
    }

    @Override
    String pollUrl() {
        return "/api/oled";
    }

    @Override
    long pollDelay() {
        return 3000;
    }

    @Override
    void onData(JSONObject d) throws JSONException {
        data = d;
        shown.clear();
        JSONArray list = d.getJSONArray("list");
        for (int i = 0; i < list.length(); i++) shown.add(list.getInt(i));
    }

    private JSONObject custom(int id) {
        JSONArray c = data.optJSONArray("custom");
        JSONObject o = c == null ? null : c.optJSONObject(id - 10);
        return o == null ? new JSONObject() : o;
    }

    private String unit(int id) {
        if (id == 6) return "";
        return id >= 10 ? custom(id).optString("unit") : data.optJSONArray("units").optString(id);
    }

    private String name(int id) {
        String n;
        switch (id) {
            case 0: n = "Spannung"; break;
            case 2: n = "Ladedruck"; break;
            case 3: n = "Verbrauch"; break;
            case 4: n = "Durchschnitt"; break;
            case 6: n = "Codeblock"; break;
            default:
                JSONObject c = custom(id);
                n = "★ " + (c.optString("title").isEmpty()
                        ? "MWB " + c.optInt("g") + " Feld " + c.optInt("f") : c.optString("title"));
        }
        return unit(id).isEmpty() ? n : n + " [" + unit(id) + "]";
    }

    private List<Integer> all() {
        List<Integer> out = new ArrayList<>(shown);
        for (int id : BASE) if (!out.contains(id)) out.add(id);
        for (int i = 0; i < 8; i++) if (custom(10 + i).optInt("g") > 0 && !out.contains(10 + i)) out.add(10 + i);
        return out;
    }

    @NonNull
    @Override
    public Template onGetTemplate() {
        List<Integer> all = data == null ? Collections.emptyList() : all();
        if (page * MAX_ROWS >= all.size()) page = 0;

        ItemList.Builder list = new ItemList.Builder();
        for (int i = 0; i < MAX_ROWS; i++) {
            int index = page * MAX_ROWS + i;
            if (index >= all.size()) {
                String text = data == null && i == 0 ? (ready() ? "Wird geladen …" : linkText()) : "–";
                list.addItem(row("Bildschirm", text, null));
                continue;
            }
            int id = all.get(index);
            int pos = shown.indexOf(id);
            list.addItem(row("Bildschirm", (pos >= 0 ? (pos + 1) + ". " : "Ausgeblendet · ") + name(id),
                    () -> open(new Item(id))));
        }
        return new ListTemplate.Builder().setTitle("OLED").setHeaderAction(Action.BACK)
                .setActionStrip(new ActionStrip.Builder().addAction(iconAction(R.drawable.ic_next, () -> {
                    page++;
                    invalidate();
                })).build())
                .setSingleList(list.build()).build();
    }

    private void saveOrder(Screen from, List<Integer> order) {
        StringBuilder sb = new StringBuilder();
        for (int id : order) sb.append(sb.length() == 0 ? "" : ",").append(id);
        send("/api/oled/save?list=" + sb, d -> {
            shown.clear();
            shown.addAll(order);
            from.invalidate();
        });
    }

    /** Ein einzelner Bildschirm: verschieben, ausblenden, umbenennen, löschen. */
    private final class Item extends Screen {

        private final int id;

        Item(int id) {
            super(OledScreen.this.getCarContext());
            this.id = id;
        }

        private void move(int by) {
            List<Integer> order = new ArrayList<>(shown);
            int from = order.indexOf(id), to = from + by;
            if (from < 0 || to < 0 || to >= order.size()) return;
            Collections.swap(order, from, to);
            saveOrder(this, order);
        }

        private void toggle() {
            List<Integer> order = new ArrayList<>(shown);
            if (order.contains(id)) {
                if (order.size() == 1) {
                    toast("Ein Bildschirm muss übrig bleiben");
                    return;
                }
                order.remove(Integer.valueOf(id));
            } else if (order.size() >= MAX_SCREENS) {
                toast("Höchstens " + MAX_SCREENS + " Bildschirme");
                return;
            } else {
                order.add(id);
            }
            saveOrder(this, order);
        }

        private void delete() {
            open(new ConfirmScreen(getCarContext(), "Messwert löschen", name(id) + " endgültig löschen?", () -> {
                finish();
                send("/api/oled/delete?slot=" + (id - 10), d -> toast("Gelöscht"));
            }));
        }

        @NonNull
        @Override
        public Template onGetTemplate() {
            int pos = shown.indexOf(id);
            Pane.Builder pane = new Pane.Builder()
                    .addRow(row("Bildschirm", name(id), null))
                    .addRow(row("Position", pos >= 0 ? (pos + 1) + " von " + shown.size() : "Ausgeblendet", null));

            ActionStrip.Builder strip = new ActionStrip.Builder();
            if (id != 6) {
                strip.addAction(iconAction(R.drawable.ic_edit, () -> {
                    // Schließt sich zuerst, sonst wären es zu viele Schritte für Android Auto
                    finish();
                    OledScreen.this.open(new Label(id));
                }));
            }
            if (pos >= 0) {
                pane.addAction(textAction("Nach oben", () -> move(-1)));
                pane.addAction(textAction("Nach unten", () -> move(1)));
                strip.addAction(textAction("Ausblenden", this::toggle));
            } else {
                pane.addAction(textAction("Anzeigen", this::toggle));
                if (id >= 10) pane.addAction(textAction("Löschen", this::delete));
            }
            PaneTemplate.Builder t = new PaneTemplate.Builder(pane.build()).setTitle("Bildschirm").setHeaderAction(Action.BACK);
            if (id != 6 || pos >= 0) t.setActionStrip(strip.build());
            return t.build();
        }
    }

    /** Bezeichnung eintippen (max. 9 Zeichen, leer = Standard). */
    private final class Label extends Screen {

        private final int id;

        Label(int id) {
            super(OledScreen.this.getCarContext());
            this.id = id;
        }

        @NonNull
        @Override
        public Template onGetTemplate() {
            return new SearchTemplate.Builder(new SearchTemplate.SearchCallback() {
                @Override
                public void onSearchSubmitted(@NonNull String text) {
                    finish();
                    send("/api/oled/unit?id=" + id + "&n=" + enc(text.trim()), d -> toast("Bezeichnung gespeichert"));
                }
            }).setHeaderAction(Action.BACK).setSearchHint("Bezeichnung, max. 9 Zeichen")
                    .setInitialSearchText(unit(id))
                    .setItemList(new ItemList.Builder().setNoItemsMessage("Ohne Umlaute, leer = Standard").build())
                    .build();
        }
    }
}
