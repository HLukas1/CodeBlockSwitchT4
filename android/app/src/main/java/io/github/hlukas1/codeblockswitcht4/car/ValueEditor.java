package io.github.hlukas1.codeblockswitcht4.car;

import androidx.annotation.NonNull;
import androidx.car.app.CarContext;
import androidx.car.app.Screen;
import androidx.car.app.model.Action;
import androidx.car.app.model.ActionStrip;
import androidx.car.app.model.Pane;
import androidx.car.app.model.PaneTemplate;
import androidx.car.app.model.Template;

import java.util.function.IntConsumer;
import java.util.function.IntFunction;

/** Wert mit − und + ändern; die Schrittweite lässt sich umschalten. */
final class ValueEditor extends Screen {

    private final String title;
    private final String info;
    private final int min;
    private final int max;
    private final int[] steps;
    private final IntFunction<String> format;
    private final IntConsumer save;
    private int value;
    private int step;

    ValueEditor(CarContext context, String title, String info, int value, int min, int max, int[] steps,
                IntFunction<String> format, IntConsumer save) {
        super(context);
        this.title = title;
        this.info = info;
        this.value = value;
        this.min = min;
        this.max = max;
        this.steps = steps;
        this.format = format;
        this.save = save;
    }

    private void change(int by) {
        value = Math.max(min, Math.min(max, value + by));
        invalidate();
    }

    @NonNull
    @Override
    public Template onGetTemplate() {
        Pane pane = new Pane.Builder()
                .addRow(T4Screen.row("Wert", format.apply(value), null))
                .addRow(T4Screen.row("Schritt", format.apply(steps[step]), null))
                .addRow(T4Screen.row("Info", info, null))
                .addAction(T4Screen.textAction("−", () -> change(-steps[step])))
                .addAction(T4Screen.textAction("+", () -> change(steps[step])))
                .build();

        ActionStrip.Builder strip = new ActionStrip.Builder();
        if (steps.length > 1) {
            strip.addAction(new Action.Builder()
                    .setIcon(new androidx.car.app.model.CarIcon.Builder(androidx.core.graphics.drawable.IconCompat
                            .createWithResource(getCarContext(), io.github.hlukas1.codeblockswitcht4.R.drawable.ic_step)).build())
                    .setOnClickListener(() -> {
                        step = (step + 1) % steps.length;
                        invalidate();
                    }).build());
        }
        strip.addAction(T4Screen.textAction("Speichern", () -> {
            finish();
            save.accept(value);
        }));
        return new PaneTemplate.Builder(pane).setTitle(title).setHeaderAction(Action.BACK)
                .setActionStrip(strip.build()).build();
    }
}
