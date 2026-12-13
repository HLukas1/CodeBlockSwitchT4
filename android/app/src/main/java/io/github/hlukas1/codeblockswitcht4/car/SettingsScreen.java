package io.github.hlukas1.codeblockswitcht4.car;

import androidx.annotation.NonNull;
import androidx.car.app.CarContext;
import androidx.car.app.model.Action;
import androidx.car.app.model.ItemList;
import androidx.car.app.model.ListTemplate;
import androidx.car.app.model.Row;
import androidx.car.app.model.Template;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Locale;
import java.util.function.IntFunction;

/** Einstellungen des Geräts. */
final class SettingsScreen extends T4Screen {

    private JSONObject data;

    SettingsScreen(CarContext context) {
        super(context);
    }

    @Override
    String pollUrl() {
        return "/api/settings";
    }

    @Override
    long pollDelay() {
        return 1500;
    }

    @Override
    void onData(JSONObject d) {
        data = d;
    }

    private static String de(double v, int digits, String unit) {
        return String.format(Locale.GERMANY, "%." + digits + "f %s", v, unit);
    }

    // Intern ganze Zahlen: Sekunden x10, Volt x100, Prozent x10
    private int get(JSONObject d, String key) {
        double v = d.optDouble(key, 0);
        switch (key) {
            case "lp":
            case "dp":
                return (int) Math.round(v / 100);
            case "vo":
                return (int) Math.round(v * 100);
            default:
                return (int) Math.round(v * 10);
        }
    }

    private void save(int lp, int dp, int vo, int sp) {
        send(String.format(Locale.US, "/api/settings/save?lp=%d&dp=%d&vo=%.2f&sp=%.1f", lp * 100, dp * 100, vo / 100.0, sp / 10.0),
                d -> toast("Gespeichert"));
    }

    private void save(String key, int value) {
        save("lp".equals(key) ? value : get(data, "lp"), "dp".equals(key) ? value : get(data, "dp"),
                "vo".equals(key) ? value : get(data, "vo"), "sp".equals(key) ? value : get(data, "sp"));
    }

    private Row setting(String key, String title, String info, String extra, int min, int max, int[] steps, IntFunction<String> format) {
        if (data == null) return row(title, ready() ? "Wird geladen …" : linkText(), null);
        return row(title, format.apply(get(data, key)) + extra, () ->
                open(new ValueEditor(getCarContext(), title, info, get(data, key), min, max, steps, format, v -> save(key, v))));
    }

    @NonNull
    @Override
    public Template onGetTemplate() {
        String volt = data == null ? "" : " · gemessen " + de(data.optDouble("volt"), 2, "V");
        IntFunction<String> seconds = v -> de(v / 10.0, 1, "s");
        ItemList list = new ItemList.Builder()
                .addItem(setting("lp", "Langer Druck", "Zeit zum Umschalten des Codeblocks am Taster", "", 10, 100, new int[]{5}, seconds))
                .addItem(setting("dp", "Diagnose aus / an", "Mindestens 1 s länger als der lange Druck", "", 20, 200, new int[]{5}, seconds))
                .addItem(setting("vo", "Spannungskorrektur", "Mit einem Multimeter an der Batterie vergleichen", volt, -300, 300,
                        new int[]{5, 1, 50}, v -> de(v / 100.0, 2, "V")))
                .addItem(setting("sp", "Geschwindigkeitsabweichung", "(GPS ÷ Steuergerät − 1) × 100", "", -150, 150,
                        new int[]{1, 10}, v -> de(v / 10.0, 1, "%")))
                .addItem(row("Gefundene Baudraten", bauds(), null))
                .addItem(row("Standardwerte", "Alle vier Einstellungen zurücksetzen", this::defaults))
                .build();
        return new ListTemplate.Builder().setTitle("Einstellungen").setHeaderAction(Action.BACK).setSingleList(list).build();
    }

    private String bauds() {
        JSONObject b = data == null ? null : data.optJSONObject("bauds");
        if (b == null) return "–";
        StringBuilder sb = new StringBuilder();
        for (String[] e : Ecus.LIST) {
            if (!b.has(e[0])) continue;
            if (sb.length() > 0) sb.append(" · ");
            sb.append(e[0]).append(": ").append(b.optInt(e[0]));
        }
        return sb.length() == 0 ? "Noch nicht ermittelt" : sb.toString();
    }

    private void defaults() {
        if (data == null) return;
        open(new ConfirmScreen(getCarContext(), "Standardwerte", "Alle vier Einstellungen auf Standard zurücksetzen?", () -> {
            try {
                JSONObject def = data.getJSONObject("def");
                save(get(def, "lp"), get(def, "dp"), get(def, "vo"), get(def, "sp"));
            } catch (JSONException e) {
                toast("Standardwerte nicht gefunden");
            }
        }));
    }
}
