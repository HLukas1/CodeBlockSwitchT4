package io.github.hlukas1.codeblockswitcht4;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

public class FramesTest {

    /** So zerlegt BleApi::send() in der Firmware eine Antwort. */
    private static byte[][] firmware(int id, int status, String body, int mtu) {
        byte[] data = body.getBytes(StandardCharsets.UTF_8);
        int room = mtu - 6, pos = 0, seq = 0;
        java.util.List<byte[]> out = new java.util.ArrayList<>();
        do {
            int head = seq == 0 ? 5 : 3;
            int n = Math.min(data.length - pos, room + 3 - head);
            byte[] f = new byte[head + n];
            f[0] = (byte) id;
            f[2] = (byte) seq;
            if (seq == 0) {
                f[1] = 1;
                f[3] = (byte) (status >> 8);
                f[4] = (byte) status;
            }
            System.arraycopy(data, pos, f, head, n);
            pos += n;
            if (pos >= data.length) f[1] |= 2;
            out.add(f);
            seq++;
        } while (pos < data.length);
        return out.toArray(new byte[0][]);
    }

    private static void roundTrip(String body, int mtu) {
        FrameReader r = new FrameReader();
        r.start(200);
        byte[][] frames = firmware(200, 409, body, mtu);
        for (int i = 0; i < frames.length; i++) {
            assertEquals(i == frames.length - 1 ? FrameReader.Result.DONE : FrameReader.Result.MORE, r.add(frames[i]));
        }
        assertEquals(409, r.status());
        assertEquals(body, r.body());
    }

    @Test
    public void responses() {
        roundTrip("", 247);
        roundTrip("{\"ok\":true}", 23);
        StringBuilder big = new StringBuilder();
        for (int i = 0; i < 4000; i++) big.append("ä€x");   // > 256 Pakete bei kleiner MTU
        roundTrip(big.toString(), 23);
        roundTrip(big.toString(), 247);
    }

    @Test
    public void lostAndForeignFrames() {
        byte[][] f = firmware(5, 200, "0123456789012345678901234567890123456789", 23);
        FrameReader r = new FrameReader();
        r.start(5);
        assertEquals(FrameReader.Result.MORE, r.add(f[0]));
        assertEquals(FrameReader.Result.IGNORED, r.add(firmware(4, 200, "x", 23)[0]));
        assertEquals(FrameReader.Result.BROKEN, r.add(f[2]));
    }

    @Test
    public void requests() {
        String line = "POST /api/oled/custom?title=K%C3%BChlmittel&g=7&f=4";
        for (int payload : new int[]{20, 50, 244}) {
            byte[][] frames = Frames.split(7, line, payload);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            for (int i = 0; i < frames.length; i++) {
                assertEquals(7, frames[i][0]);
                assertEquals(i == frames.length - 1 ? 1 : 0, frames[i][1]);
                assertEquals(true, frames[i].length <= payload);
                out.write(frames[i], 2, frames[i].length - 2);
            }
            assertEquals(line, new String(out.toByteArray(), StandardCharsets.UTF_8));
        }
    }
}
