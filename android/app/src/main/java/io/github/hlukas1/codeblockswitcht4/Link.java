package io.github.hlukas1.codeblockswitcht4;

import android.content.Context;

import java.util.concurrent.CopyOnWriteArraySet;

/**
 * Verbindung zum Gerät. Handy-Oberfläche und Android Auto benutzen dieselbe
 * Instanz, es gibt also immer nur eine Bluetooth-Verbindung.
 * Alle Methoden und Rückrufe laufen im Haupt-Thread.
 */
public abstract class Link {

    public enum State {
        NO_PERMISSION, BLUETOOTH_OFF, NOT_PAIRED, SEARCHING, PAIRING,
        PAIR_FAILED, BOND_LOST, CONNECTING, READY
    }

    public interface Reply {
        /** status 0 = Gerät nicht erreichbar, sonst wie bei HTTP. */
        void onReply(int status, String body);
    }

    public interface Listener {
        void onLinkState(State state);
    }

    private static Link instance;

    public static Link get(Context context) {
        if (instance == null) instance = new BleLink(context.getApplicationContext());
        return instance;
    }

    /** Für Tests und die Vorführung ohne Gerät. */
    public static void replace(Link link) {
        instance = link;
    }

    /** Hinweis fürs Autodisplay, solange keine Verbindung besteht. */
    public static String text(State state) {
        switch (state) {
            case BLUETOOTH_OFF:
                return "Bluetooth ist aus";
            case NO_PERMISSION:
                return "Berechtigung fehlt, bitte App am Handy öffnen";
            case NOT_PAIRED:
            case PAIR_FAILED:
            case BOND_LOST:
                return "Bitte am Handy neu koppeln";
            default:
                return "Verbinde …";
        }
    }

    private final CopyOnWriteArraySet<Listener> listeners = new CopyOnWriteArraySet<>();
    private State state = State.CONNECTING;

    public State state() {
        return state;
    }

    protected void setState(State next) {
        if (state == next) return;
        state = next;
        for (Listener l : listeners) l.onLinkState(next);
    }

    public void addListener(Listener l) {
        listeners.add(l);
    }

    public void removeListener(Listener l) {
        listeners.remove(l);
    }

    /** true, wenn schon einmal ein Gerät gekoppelt wurde. */
    public abstract boolean hasDevice();

    /**
     * Verbindung halten, solange jemand sie braucht.
     * canPair = Suche und Kopplung erlaubt (nur am Handy, nicht im Auto).
     */
    public abstract void acquire(Object holder, boolean canPair);

    public abstract void release(Object holder);

    /** Erneut versuchen, z. B. nach erteilter Berechtigung. */
    public abstract void retry();

    /** method = "GET" oder "POST", url = "/api/...". */
    public abstract void request(String method, String url, Reply reply);
}
