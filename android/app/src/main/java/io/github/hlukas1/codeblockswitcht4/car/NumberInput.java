package io.github.hlukas1.codeblockswitcht4.car;

import androidx.annotation.NonNull;
import androidx.car.app.CarContext;
import androidx.car.app.CarToast;
import androidx.car.app.Screen;
import androidx.car.app.model.Action;
import androidx.car.app.model.ItemList;
import androidx.car.app.model.Row;
import androidx.car.app.model.SearchTemplate;
import androidx.car.app.model.Template;

import java.util.function.IntConsumer;

/** Zahl eintippen. Während der Fahrt sperrt Android Auto die Tastatur, die Vorschläge gehen immer. */
final class NumberInput extends Screen {

    private final String hint;
    private final String label;
    private final int max;
    private final int[] suggestions;
    private final IntConsumer done;

    NumberInput(CarContext context, String hint, String label, int max, int[] suggestions, IntConsumer done) {
        super(context);
        this.hint = hint;
        this.label = label;
        this.max = max;
        this.suggestions = suggestions;
        this.done = done;
    }

    @NonNull
    @Override
    public Template onGetTemplate() {
        ItemList.Builder list = new ItemList.Builder();
        for (int n : suggestions) {
            list.addItem(new Row.Builder().setTitle(label + " " + n).setOnClickListener(() -> choose(n)).build());
        }
        return new SearchTemplate.Builder(new SearchTemplate.SearchCallback() {
            @Override
            public void onSearchSubmitted(@NonNull String text) {
                int n;
                try {
                    n = Integer.parseInt(text.trim());
                } catch (NumberFormatException e) {
                    n = 0;
                }
                if (n >= 1 && n <= max) choose(n);
                else CarToast.makeText(getCarContext(), "Bitte 1 bis " + max + " eingeben", CarToast.LENGTH_LONG).show();
            }
        }).setHeaderAction(Action.BACK).setSearchHint(hint).setItemList(list.build()).build();
    }

    private void choose(int n) {
        finish();
        done.accept(n);
    }
}
