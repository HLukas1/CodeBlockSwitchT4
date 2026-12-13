package io.github.hlukas1.codeblockswitcht4.car;

import androidx.annotation.NonNull;
import androidx.car.app.CarContext;
import androidx.car.app.Screen;
import androidx.car.app.model.Action;
import androidx.car.app.model.MessageTemplate;
import androidx.car.app.model.Template;

/** Rückfrage wie in der Handy-App. */
final class ConfirmScreen extends Screen {

    private final String title;
    private final String text;
    private final Runnable yes;

    ConfirmScreen(CarContext context, String title, String text, Runnable yes) {
        super(context);
        this.title = title;
        this.text = text;
        this.yes = yes;
    }

    @NonNull
    @Override
    public Template onGetTemplate() {
        return new MessageTemplate.Builder(text)
                .setTitle(title)
                .setHeaderAction(Action.BACK)
                .addAction(T4Screen.textAction("Ja", () -> {
                    finish();
                    yes.run();
                }))
                .addAction(T4Screen.textAction("Abbrechen", this::finish))
                .build();
    }
}
