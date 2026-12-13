package io.github.hlukas1.codeblockswitcht4.car;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.content.Intent;
import android.os.Looper;

import androidx.car.app.OnDoneCallback;
import androidx.car.app.Screen;
import androidx.car.app.ScreenManager;
import androidx.car.app.model.Action;
import androidx.car.app.model.ActionStrip;
import androidx.car.app.model.GridItem;
import androidx.car.app.model.GridTemplate;
import androidx.car.app.model.Item;
import androidx.car.app.model.ItemList;
import androidx.car.app.model.ListTemplate;
import androidx.car.app.model.MessageTemplate;
import androidx.car.app.model.OnClickDelegate;
import androidx.car.app.model.PaneTemplate;
import androidx.car.app.model.Row;
import androidx.car.app.model.SearchTemplate;
import androidx.car.app.model.Template;
import androidx.car.app.testing.SessionController;
import androidx.car.app.testing.TestCarContext;
import androidx.lifecycle.Lifecycle;
import androidx.test.core.app.ApplicationProvider;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;

import java.time.Duration;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import io.github.hlukas1.codeblockswitcht4.DemoLink;
import io.github.hlukas1.codeblockswitcht4.Link;

/**
 * Klickt jeden erreichbaren Auto-Bildschirm durch. Beim Erzeugen der Vorlagen prüft die
 * Google-Bibliothek selbst die Grenzen (Aktionen, Zeilen, Titel), hier zusätzlich:
 * höchstens 5 Schritte und kein Neuzeichnen, das als weiterer Schritt zählt.
 */
@RunWith(RobolectricTestRunner.class)
public class CarScreensTest {

    private static final int MAX_STEPS = 5;

    private TestCarContext car;

    private void start() {
        if (car != null) car.getLifecycleOwner().mRegistry.setCurrentState(Lifecycle.State.DESTROYED);
        Link.replace(new DemoLink());
        FaultScreen.ecu = "01";
        car = TestCarContext.createCarContext(ApplicationProvider.getApplicationContext());
        new SessionController(new T4CarService.CarSession(), car, new Intent())
                .moveToState(Lifecycle.State.RESUMED);
        // Nachgeladene Bildschirme richten sich nach diesem Zustand
        car.getLifecycleOwner().mRegistry.setCurrentState(Lifecycle.State.RESUMED);
        idle(300);
    }

    private static void idle(long ms) {
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms));
    }

    private ScreenManager manager() {
        return car.getCarService(ScreenManager.class);
    }

    private Screen top() {
        return manager().getTop();
    }

    private static Template template(Screen s) {
        try {
            java.lang.reflect.Method m = s.getClass().getMethod("onGetTemplate");
            m.setAccessible(true);
            return (Template) m.invoke(s);
        } catch (java.lang.reflect.InvocationTargetException e) {
            throw new AssertionError(s.getClass().getSimpleName() + ": " + e.getCause(), e.getCause());
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }

    private static void addStrip(List<OnClickDelegate> out, ActionStrip strip) {
        if (strip != null) addActions(out, strip.getActions());
    }

    private static void addActions(List<OnClickDelegate> out, List<Action> actions) {
        for (Action a : actions) if (a.getOnClickDelegate() != null) out.add(a.getOnClickDelegate());
    }

    private static List<Item> items(Template t) {
        ItemList list = t instanceof ListTemplate ? ((ListTemplate) t).getSingleList()
                : t instanceof GridTemplate ? ((GridTemplate) t).getSingleList()
                : t instanceof SearchTemplate ? ((SearchTemplate) t).getItemList() : null;
        return list == null ? new ArrayList<>() : list.getItems();
    }

    private static List<OnClickDelegate> clicks(Template t) {
        List<OnClickDelegate> out = new ArrayList<>();
        for (Item i : items(t)) {
            OnClickDelegate d = i instanceof Row ? ((Row) i).getOnClickDelegate() : ((GridItem) i).getOnClickDelegate();
            if (d != null) out.add(d);
        }
        if (t instanceof ListTemplate) addStrip(out, ((ListTemplate) t).getActionStrip());
        if (t instanceof GridTemplate) addStrip(out, ((GridTemplate) t).getActionStrip());
        if (t instanceof PaneTemplate) {
            addActions(out, ((PaneTemplate) t).getPane().getActions());
            addStrip(out, ((PaneTemplate) t).getActionStrip());
        }
        if (t instanceof MessageTemplate) addActions(out, ((MessageTemplate) t).getActions());
        return out;
    }

    private static boolean loading(Template t) {
        return t instanceof GridTemplate && ((GridTemplate) t).isLoading();
    }

    /** Alles, was sich beim Neuzeichnen nicht ändern darf. */
    private static String shape(Template t) {
        StringBuilder sb = new StringBuilder(t.getClass().getSimpleName());
        if (t instanceof ListTemplate) sb.append(((ListTemplate) t).getTitle());
        if (t instanceof GridTemplate) sb.append(((GridTemplate) t).getTitle());
        if (t instanceof PaneTemplate) {
            sb.append(((PaneTemplate) t).getTitle());
            for (Row r : ((PaneTemplate) t).getPane().getRows()) sb.append('|').append(r.getTitle());
        }
        if (t instanceof MessageTemplate) sb.append(((MessageTemplate) t).getTitle());
        for (Item i : items(t)) {
            sb.append('|').append(i instanceof Row ? ((Row) i).getTitle() : ((GridItem) i).getTitle());
        }
        return sb.toString();
    }

    private static void click(OnClickDelegate d) {
        d.sendClick(new OnDoneCallback() {
        });
        Shadows.shadowOf(Looper.getMainLooper()).idle();
    }

    /** Schritte = Bildschirme im Stapel, Live ist der erste. */
    private int steps() {
        return manager().getStackSize();
    }

    @Test
    public void everyScreenObeysTheRules() {
        ArrayDeque<int[]> paths = new ArrayDeque<>();
        Set<String> seen = new HashSet<>();
        Set<String> classes = new HashSet<>();
        paths.add(new int[0]);

        while (!paths.isEmpty()) {
            int[] path = paths.poll();
            start();
            for (int c : path) {
                Screen before = top();
                Template t = template(before);
                List<OnClickDelegate> clicks = clicks(t);
                if (c >= clicks.size()) break;
                click(clicks.get(c));
                if (top() == before) assertEquals("Neuer Schritt durch Antippen in " + before, shape(t), shape(template(before)));
                idle(2500);
            }

            Screen s = top();
            Template t = template(s);
            String name = s.getClass().getSimpleName();
            assertTrue(name + " braucht " + steps() + " Schritte", steps() <= MAX_STEPS);
            if (steps() == MAX_STEPS) {
                assertTrue(name + " darf nicht der letzte Schritt sein",
                        t instanceof PaneTemplate || t instanceof MessageTemplate);
            }
            assertTrue(name, items(t).size() <= 6);

            idle(4000);
            if (top() == s && !loading(t)) assertEquals("Neuer Schritt durch Aktualisieren", shape(t), shape(template(s)));

            classes.add(name);
            if (!seen.add(steps() + shape(t) + clicks(t).size()) || path.length >= 7) continue;
            for (int i = 0; i < clicks(t).size(); i++) {
                int[] next = Arrays.copyOf(path, path.length + 1);
                next[path.length] = i;
                paths.add(next);
            }
        }
        System.out.println("Besucht: " + new java.util.TreeSet<>(classes) + ", Zustände: " + seen.size());
        for (String c : new String[]{"LiveScreen", "MenuScreen", "CodeblockScreen", "MwbScreen", "FaultScreen", "Detail", "EcuPicker",
                "OledScreen", "Item", "Label", "ServiceScreen", "SettingsScreen", "ValueEditor", "NumberInput", "ConfirmScreen"}) {
            assertTrue(c + " nicht erreicht", classes.contains(c));
        }
    }

    @Test
    public void codeblockCanBeSwitchedWhileDriving() {
        start();
        Screen s = new CodeblockScreen(car);
        manager().push(s);
        idle(500);
        assertEquals("102 PS", text((PaneTemplate) template(s), 0));

        OnClickDelegate ask = clicks(template(s)).get(0);
        assertEquals("Umschalten darf nicht nur im Stand gehen", false, ask.isParkedOnly());
        click(ask);
        OnClickDelegate yes = clicks(template(top())).get(0);
        assertEquals(false, yes.isParkedOnly());
        click(yes);
        idle(2500);

        assertEquals(s, top());
        assertEquals("138 PS", text((PaneTemplate) template(s), 0));
        assertTrue(text((PaneTemplate) template(s), 1).contains("Zündung"));
    }

    @Test
    public void readsAllEcus() {
        start();
        FaultScreen s = new FaultScreen(car);
        manager().push(s);
        idle(1000);
        click(((Row) items(template(s)).get(0)).getOnClickDelegate());
        click(((ListTemplate) template(top())).getActionStrip().getActions().get(0).getOnClickDelegate());
        assertEquals(s, top());
        click(((Row) items(template(s)).get(1)).getOnClickDelegate());
        idle(30000);
        assertEquals("6 Fehler · Seite 1 von 2", ((Row) items(template(s)).get(1)).getTexts().get(0).toString());
    }

    @Test
    public void unpairedScreenBuilds() {
        start();
        template(new NotPairedScreen(car));
    }

    private static String text(PaneTemplate t, int row) {
        return t.getPane().getRows().get(row).getTexts().get(0).toString();
    }
}
