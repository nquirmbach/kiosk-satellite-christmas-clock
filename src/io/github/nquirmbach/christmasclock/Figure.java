package io.github.nquirmbach.christmasclock;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import java.util.function.Consumer;

abstract class Figure {
    static final int CREAM = 0xfffff4dc;
    static final int GOLD = 0xffffcf68;
    static final int RED = 0xffcb3440;
    static final int DARK = 0xff342138;
    static final int COAT = 0xffb65e32;
    static final int ANTLER = 0xff683729;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    final Path path = new Path();

    Figure() {
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
    }

    abstract void draw(Canvas canvas, int width, int height, float progress);

    static final class Sprite {
        private final Bitmap image;
        private final Rect bounds;
        private final Paint filter = new Paint(Paint.FILTER_BITMAP_FLAG);

        Sprite(Rect bounds, float scale, Consumer<Canvas> renderer) {
            this.bounds = bounds;
            image = Bitmap.createBitmap(Math.round(bounds.width() * scale),
                    Math.round(bounds.height() * scale), Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(image);
            canvas.scale(scale, scale);
            canvas.translate(-bounds.left, -bounds.top);
            renderer.accept(canvas);
        }

        void draw(Canvas canvas) {
            canvas.drawBitmap(image, null, bounds, filter);
        }
    }

    static float ease(float t) {
        t = Math.min(1, Math.max(0, t));
        return t * t * (3 - 2 * t);
    }

    static float sin(double angle) {
        return (float) Math.sin(angle);
    }

    void box(Canvas c, int color, float left, float top, float right, float bottom, float radius) {
        paint.setColor(color);
        c.drawRoundRect(left, top, right, bottom, radius, radius, paint);
    }

    void oval(Canvas c, int color, float x, float y, float rx, float ry) {
        paint.setColor(color);
        c.drawOval(x - rx, y - ry, x + rx, y + ry, paint);
    }

    void dot(Canvas c, int color, float x, float y, float r) {
        oval(c, color, x, y, r, r);
    }

    void line(Canvas c, int color, float weight, float x, float y, float ex, float ey) {
        paint.setStrokeWidth(weight);
        paint.setColor(color);
        c.drawLine(x, y, ex, ey, paint);
    }

    void curve(Canvas c, int color, float weight, float x, float y, float cx, float cy, float ex, float ey) {
        path.rewind();
        path.moveTo(x, y);
        path.quadTo(cx, cy, ex, ey);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(weight);
        paint.setColor(color);
        c.drawPath(path, paint);
        paint.setStyle(Paint.Style.FILL);
    }

    void fill(Canvas c, int color) {
        path.close();
        paint.setColor(color);
        c.drawPath(path, paint);
        path.rewind();
    }
}
