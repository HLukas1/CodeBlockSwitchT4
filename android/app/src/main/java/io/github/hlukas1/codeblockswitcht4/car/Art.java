package io.github.hlukas1.codeblockswitcht4.car;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.text.TextUtils;

import java.util.List;

/** Zeichnet das große Bild der Medien-Ansicht, in den Farben der Handy-App. */
final class Art {

    static final int SIZE = 480;
    private static final int GAP = 10;

    /** Ein Feld im Bild. */
    static final class Cell {
        final String name, value, unit;

        Cell(String name, String value, String unit) {
            this.name = name;
            this.value = value.isEmpty() || value.equals("-") ? "–" : value;
            this.unit = unit;
        }

        @Override
        public String toString() {
            return name + '|' + value + '|' + unit;
        }
    }

    private Art() {
    }

    private static Bitmap blank() {
        Bitmap b = Bitmap.createBitmap(SIZE, SIZE, Bitmap.Config.RGB_565);
        b.eraseColor(Color.BLACK);
        return b;
    }

    /** 1 bis 6 Werte als Kacheln. */
    static Bitmap values(List<Cell> cells) {
        Bitmap bitmap = blank();
        Canvas c = new Canvas(bitmap);
        int cols = cells.size() > 2 ? 2 : 1;
        int rows = Math.max(1, (cells.size() + cols - 1) / cols);
        float w = (SIZE - GAP * (cols + 1)) / (float) cols, h = (SIZE - GAP * (rows + 1)) / (float) rows;

        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setTextAlign(Paint.Align.CENTER);
        for (int i = 0; i < cells.size(); i++) {
            Cell cell = cells.get(i);
            float x = GAP + (i % cols) * (w + GAP), y = GAP + (i / cols) * (h + GAP), mid = x + w / 2, room = w - 24;
            p.setTypeface(Typeface.DEFAULT);
            p.setColor(Tile.SURFACE);
            c.drawRoundRect(x, y, x + w, y + h, 20, 20, p);

            float small = Math.min(h * 0.18f, 44);
            p.setColor(Tile.MUTED);
            Tile.fit(p, cell.name, small, room);
            c.drawText(cell.name, mid, y + h * 0.24f, p);
            Tile.fit(p, cell.unit, small, room);
            c.drawText(cell.unit, mid, y + h * 0.9f, p);

            p.setTypeface(Typeface.DEFAULT_BOLD);
            p.setColor(cell.value.equals("–") ? Tile.FAINT : Tile.TEXT);
            Tile.fit(p, cell.value, h * 0.42f, room);
            c.drawText(cell.value, mid, y + h * 0.53f + p.getTextSize() * 0.36f, p);
        }
        return bitmap;
    }

    /** Überschrift mit Text darunter, die Schrift wird bei viel Text kleiner. */
    static Bitmap text(String head, String body) {
        Bitmap bitmap = blank();
        Canvas c = new Canvas(bitmap);
        int pad = 28, width = SIZE - 2 * pad;

        TextPaint p = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        p.setTypeface(Typeface.DEFAULT_BOLD);
        p.setColor(Tile.ACCENT);
        Tile.fit(p, head, 40, width);
        c.drawText(head, pad, 64, p);

        p.setTypeface(Typeface.DEFAULT);
        p.setColor(Tile.TEXT);
        int room = SIZE - 96 - pad;
        StaticLayout layout = null;
        for (float size = 40; size >= 24; size -= 4) {
            p.setTextSize(size);
            layout = StaticLayout.Builder.obtain(body, 0, body.length(), p, width)
                    .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                    .setMaxLines((int) (room / (size * 1.2f)))
                    .setEllipsize(TextUtils.TruncateAt.END).build();
            if (layout.getLineCount() == 0 || layout.getEllipsisCount(layout.getLineCount() - 1) == 0
                    && layout.getLineEnd(layout.getLineCount() - 1) >= body.length()) break;
        }
        c.translate(pad, 92);
        layout.draw(c);
        return bitmap;
    }
}
