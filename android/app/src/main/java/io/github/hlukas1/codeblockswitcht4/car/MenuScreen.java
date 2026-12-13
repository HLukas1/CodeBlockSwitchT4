package io.github.hlukas1.codeblockswitcht4.car;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.car.app.CarContext;
import androidx.car.app.Screen;
import androidx.car.app.model.Action;
import androidx.car.app.model.ItemList;
import androidx.car.app.model.ListTemplate;
import androidx.car.app.model.Row;
import androidx.car.app.model.Template;

import java.util.function.Function;

import io.github.hlukas1.codeblockswitcht4.R;

/** Alle Bereiche der Handy-App. */
final class MenuScreen extends T4Screen {

    MenuScreen(CarContext context) {
        super(context);
    }

    @Override
    String pollUrl() {
        return null;
    }

    @NonNull
    @Override
    public Template onGetTemplate() {
        ItemList list = new ItemList.Builder()
                .addItem(entry("Codeblock", "102 PS / 138 PS umschalten", R.drawable.ic_bolt, CodeblockScreen::new))
                .addItem(entry("Messwerte", "Messwerteblöcke 1–255", R.drawable.ic_grid, MwbScreen::new))
                .addItem(entry("Fehler", "Fehlerspeicher lesen und löschen", R.drawable.ic_fault, FaultScreen::new))
                .addItem(entry("OLED", "Bildschirme und Reihenfolge", R.drawable.ic_oled, OledScreen::new))
                .addItem(entry("Service", "Service-Intervall im Kombiinstrument", R.drawable.ic_service, ServiceScreen::new))
                .addItem(entry("Einstellungen", "Taster, Spannung, Verbrauch", R.drawable.ic_settings, SettingsScreen::new))
                .build();
        return new ListTemplate.Builder().setTitle("Menü").setHeaderAction(Action.BACK).setSingleList(list).build();
    }

    private Row entry(String title, String text, @DrawableRes int res, Function<CarContext, Screen> target) {
        return new Row.Builder().setTitle(title).addText(text).setImage(icon(res), Row.IMAGE_TYPE_ICON)
                .setBrowsable(true).setOnClickListener(() -> open(target.apply(getCarContext()))).build();
    }
}
