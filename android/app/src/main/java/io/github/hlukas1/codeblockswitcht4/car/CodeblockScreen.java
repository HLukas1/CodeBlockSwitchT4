package io.github.hlukas1.codeblockswitcht4.car;

import androidx.annotation.NonNull;
import androidx.car.app.CarContext;
import androidx.car.app.model.Action;
import androidx.car.app.model.Pane;
import androidx.car.app.model.PaneTemplate;
import androidx.car.app.model.Template;

import org.json.JSONObject;

/** Codeblock 2 (102 PS) und 3 (138 PS) umschalten. */
final class CodeblockScreen extends T4Screen {

    private JSONObject data;
    private boolean writing;

    CodeblockScreen(CarContext context) {
        super(context);
    }

    @Override
    String pollUrl() {
        return "/api/live";
    }

    @Override
    void onData(JSONObject d) {
        data = d;
        writing = false;
    }

    @NonNull
    @Override
    public Template onGetTemplate() {
        int coding = data == null ? 0 : data.optInt("coding");
        boolean cycle = data != null && data.optBoolean("cbCycle");
        boolean known = coding == 2 || coding == 3;

        String status;
        if (!ready()) status = linkText();
        else if (writing) status = "Schreibe …";
        else if (data == null) status = "Wird gelesen …";
        else if (!data.optString("cbErr").isEmpty()) status = data.optString("cbErr");
        else if (cycle) status = "Geschrieben. Zündung aus- und wieder einschalten, damit die Änderung wirksam wird.";
        else if (!data.optBoolean("diag")) status = "Diagnose ist aus";
        else status = known ? "Bereit" : "Noch nicht gelesen";

        Pane.Builder pane = new Pane.Builder()
                .addRow(row("Aktiv", known ? LiveScreen.power(coding) : coding == 0 ? "–" : "Unbekannte Codierung (" + coding + ")", null))
                .addRow(row("Status", status, null));

        if (cycle) {
            pane.addAction(textAction("Verstanden", () -> send("/api/codeblock/ack", d -> {
            })));
        } else if (ready() && known && !writing && data.optBoolean("diag")) {
            int to = coding == 2 ? 3 : 2;
            pane.addAction(textAction("Auf " + LiveScreen.power(to) + " umschalten", () -> ask(to)));
        }
        return new PaneTemplate.Builder(pane.build()).setTitle("Codeblock").setHeaderAction(Action.BACK).build();
    }

    private void ask(int to) {
        open(new ConfirmScreen(getCarContext(), "Codeblock", "Auf " + LiveScreen.power(to) + " umschalten?", () -> {
            writing = true;
            send("/api/codeblock?to=" + to, d -> {
            });
        }));
    }
}
