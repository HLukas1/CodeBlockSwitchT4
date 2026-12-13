package io.github.hlukas1.codeblockswitcht4.car;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;

import androidx.car.app.model.CarIcon;
import androidx.core.graphics.drawable.IconCompat;

/** Zeichnet einen Messwert groß auf eine Kachel, in den Farben der Handy-App. */
final class Tile {

    // Klein halten: alle Kacheln zusammen müssen in eine Übertragung (< 1 MB) passen
    static final int SIZE = 176;

    // Farben wie in APP_CSS
    static final int SURFACE = 0xFF121315;
    static final int TEXT = 0xFFF3F5F7;
    static final int MUTED = 0xFF8F969F;
    static final int FAINT = 0xFF5E646C;
    static final int ACCENT = 0xFF4FB8FF;

    private Tile() {
    }

    static CarIcon value(String value, String unit, boolean current) {
        Bitmap bitmap = Bitmap.createBitmap(SIZE, SIZE, Bitmap.Config.RGB_565);
        Canvas c = new Canvas(bitmap);
        c.drawColor(SURFACE);

        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setTextAlign(Paint.Align.CENTER);
        float mid = SIZE / 2f;

        // Am OLED angezeigter Wert: blauer Rahmen wie in der App
        if (current) {
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(6);
            p.setColor(ACCENT);
            c.drawRoundRect(3, 3, SIZE - 3, SIZE - 3, 16, 16, p);
            p.setStyle(Paint.Style.FILL);
        }

        boolean empty = value.isEmpty() || value.equals("-");
        p.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        p.setColor(empty ? FAINT : TEXT);
        fit(p, empty ? "–" : value, 72, SIZE - 24);
        c.drawText(empty ? "–" : value, mid, unit.isEmpty() ? mid + p.getTextSize() * 0.36f : 102, p);

        if (!unit.isEmpty()) {
            p.setTypeface(Typeface.DEFAULT);
            p.setColor(MUTED);
            fit(p, unit, 30, SIZE - 24);
            c.drawText(unit, mid, 146, p);
        }
        return new CarIcon.Builder(IconCompat.createWithBitmap(bitmap)).build();
    }

    static void fit(Paint p, String text, float size, float width) {
        p.setTextSize(size);
        float w = p.measureText(text);
        if (w > width) p.setTextSize(size * width / w);
    }
}
