package io.github.hlukas1.codeblockswitcht4.car;

import androidx.annotation.NonNull;
import androidx.car.app.CarContext;
import androidx.car.app.Screen;
import androidx.car.app.model.Action;
import androidx.car.app.model.MessageTemplate;
import androidx.car.app.model.Template;

/** Beim allerersten Mal muss am Handy gekoppelt werden. */
final class NotPairedScreen extends Screen {

    NotPairedScreen(CarContext context) {
        super(context);
    }

    @NonNull
    @Override
    public Template onGetTemplate() {
        return new MessageTemplate.Builder(
                "Öffne die App T4 einmal am Handy und kopple das Gerät. Starte T4 danach hier neu.")
                .setTitle("Kein Gerät gekoppelt")
                .setHeaderAction(Action.APP_ICON)
                .addAction(T4Screen.textAction("Schließen", () -> getCarContext().finishCarApp()))
                .build();
    }
}
