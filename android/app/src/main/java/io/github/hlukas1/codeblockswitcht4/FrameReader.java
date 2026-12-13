package io.github.hlukas1.codeblockswitcht4;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

/** Setzt die Antwort des Geräts aus Bluetooth-Paketen zusammen (siehe BleApi.h). */
final class FrameReader {

    enum Result { MORE, DONE, IGNORED, BROKEN }

    private final ByteArrayOutputStream data = new ByteArrayOutputStream();
    private int id = -1;
    private int nextSeq;
    private int status;

    void start(int requestId) {
        reset();
        id = requestId;
    }

    void reset() {
        id = -1;
        nextSeq = 0;
        status = 0;
        data.reset();
    }

    Result add(byte[] frame) {
        if (frame.length < 3 || (frame[0] & 0xFF) != id) return Result.IGNORED;
        boolean first = (frame[1] & 1) != 0;
        boolean last = (frame[1] & 2) != 0;

        // Ein fehlendes Paket würde die Antwort unbemerkt verfälschen
        if ((frame[2] & 0xFF) != (nextSeq & 0xFF) || first != (nextSeq == 0)) return Result.BROKEN;
        nextSeq++;

        int pos = 3;
        if (first) {
            if (frame.length < 5) return Result.BROKEN;
            status = (frame[3] & 0xFF) << 8 | (frame[4] & 0xFF);
            pos = 5;
        }
        data.write(frame, pos, frame.length - pos);
        return last ? Result.DONE : Result.MORE;
    }

    int status() {
        return status;
    }

    String body() {
        return new String(data.toByteArray(), StandardCharsets.UTF_8);
    }
}
