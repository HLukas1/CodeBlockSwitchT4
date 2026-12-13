package io.github.hlukas1.codeblockswitcht4;

import java.nio.charset.StandardCharsets;

/** Zerlegt eine Anfrage in Bluetooth-Pakete (Aufbau siehe BleApi.h). */
final class Frames {

    private Frames() {
    }

    static byte[][] split(int id, String line, int payload) {
        byte[] text = line.getBytes(StandardCharsets.UTF_8);
        int room = payload - 2;
        int count = Math.max(1, (text.length + room - 1) / room);
        byte[][] out = new byte[count][];
        for (int i = 0; i < count; i++) {
            int from = i * room;
            int n = Math.min(room, text.length - from);
            byte[] frame = new byte[n + 2];
            frame[0] = (byte) id;
            frame[1] = (byte) (i == count - 1 ? 1 : 0);
            System.arraycopy(text, from, frame, 2, n);
            out[i] = frame;
        }
        return out;
    }
}
