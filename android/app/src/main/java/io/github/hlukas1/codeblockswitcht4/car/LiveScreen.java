package io.github.hlukas1.codeblockswitcht4.car;

import androidx.annotation.NonNull;
import androidx.car.app.CarContext;
import androidx.car.app.model.Action;
import androidx.car.app.model.ActionStrip;
import androidx.car.app.model.GridItem;
import androidx.car.app.model.GridTemplate;
import androidx.car.app.model.ItemList;
import androidx.car.app.model.Template;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import io.github.hlukas1.codeblockswitcht4.Link;
import io.github.hlukas1.codeblockswitcht4.R;

/** Live-Werte als Kacheln, dieselbe Auswahl und Reihenfolge wie am OLED. */
final class LiveScreen extends T4Screen {

    private final int page;
    private JSONObject data;
    private boolean cycleShown;

    LiveScreen(CarContext context, int page) {
        super(context);
        this.page = page;
    }

    @Override
    String pollUrl() {
        return "/api/live";
    }

    @Override
    void onData(JSONObject d) {
        data = d;
        boolean cycle = d.optBoolean("cbCycle");
        if (cycle && !cycleShown) toast("Bitte Zündungswechsel durchführen");
        cycleShown = cycle;
    }

    @Override
    public void onLinkState(Link.State state) {
        // Kacheln haben keine Statuszeile, deshalb als Meldung
        if (state != Link.State.READY && state != Link.State.CONNECTING) toast(linkText());
        super.onLinkState(state);
    }

    static String power(int coding) {
        return coding == 2 ? "102 PS" : coding == 3 ? "138 PS" : "-";
    }

    @NonNull
    @Override
    public Template onGetTemplate() {
        GridTemplate.Builder template = new GridTemplate.Builder()
                .setTitle("Live")
                .setHeaderAction(page == 0 ? Action.APP_ICON : Action.BACK);

        JSONArray items = data == null ? null : data.optJSONArray("items");
        int from = page * MAX_ROWS;
        boolean more = items != null && items.length() > from + MAX_ROWS;

        ActionStrip.Builder strip = new ActionStrip.Builder();
        if (page == 0) strip.addAction(iconAction(R.drawable.ic_menu, () -> open(new MenuScreen(getCarContext()))));
        if (more) strip.addAction(iconAction(R.drawable.ic_next, () -> open(new LiveScreen(getCarContext(), page + 1))));
        if (page == 0 || more) template.setActionStrip(strip.build());

        if (items == null) return template.setLoading(true).build();

        ItemList.Builder list = new ItemList.Builder();
        list.setNoItemsMessage("Keine weiteren Werte");
        try {
            for (int i = from; i < items.length() && i < from + MAX_ROWS; i++) list.addItem(tile(items.getJSONObject(i)));
        } catch (JSONException e) {
            return template.setLoading(true).build();
        }
        return template.setSingleList(list.build()).build();
    }

    private GridItem tile(JSONObject it) throws JSONException {
        int id = it.getInt("id");
        boolean codeblockShown = data.optBoolean("cb");
        boolean current = id == 6 ? codeblockShown : !codeblockShown && data.optInt("cur", -1) == id;
        boolean valid = ready() && (it.optInt("k") == 0 || data.optBoolean("connected"));
        String value = id == 6 ? power(data.optInt("coding")) : it.optString("v");

        GridItem.Builder b = new GridItem.Builder()
                .setTitle((id >= 10 ? "★ " : "") + it.optString("n"))
                .setImage(Tile.value(valid ? value : "-", it.optString("u"), current), GridItem.IMAGE_TYPE_LARGE);
        if (id == 6) b.setOnClickListener(() -> open(new CodeblockScreen(getCarContext())));
        return b.build();
    }
}
