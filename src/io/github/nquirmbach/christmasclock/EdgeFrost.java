package io.github.nquirmbach.christmasclock;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import java.util.Random;

final class EdgeFrost {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Random random = new Random(1225);
    private final Bitmap horizontal;
    private final Bitmap vertical;
    private final Bitmap corner;
    private final float width;
    private final float height;
    private final float scale;

    EdgeFrost(int w, int h) {
        scale = Math.max(1, Math.max(w, h) / 1440f);
        width = w / scale;
        height = h / scale;
        float shortSide = Math.min(width, height);
        horizontal = rim(width, shortSide * .095f);
        vertical = rim(height, shortSide * .052f);
        corner = rosette(Math.min(width * .24f, height * .15f));
    }

    void draw(Canvas c, float ice) {
        c.save();
        c.scale(scale, scale);
        paint.setAlpha(Math.round(255 * Figure.ease(ice * 1.6f)));
        for (int side = 0; side < 4; side++) {
            Bitmap strip = side % 2 == 0 ? horizontal : vertical;
            c.drawBitmap(strip, 0, -strip.getHeight() * (1 - ice), paint);
            float growth = .22f + .78f * ice;
            c.save();
            c.scale(growth, growth);
            c.drawBitmap(corner, 0, 0, paint);
            c.restore();
            c.translate(side % 2 == 0 ? width : height, 0);
            c.rotate(90);
        }
        c.restore();
    }

    private Bitmap rim(float length, float depth) {
        Bitmap bitmap = texture(length, depth);
        Canvas c = new Canvas(bitmap);
        paint.setAlpha(255);
        paint.setShader(new LinearGradient(0, 0, 0, depth,
                new int[]{0xe4f1ffff, 0x859ee0ff, 0x373d9edd, 0x0099e5ff},
                new float[]{0, .16f, .45f, 1}, Shader.TileMode.CLAMP));
        c.drawPaint(paint);
        paint.setShader(null);
        for (float x = 0; x < length; x += range(.24f, .59f) * depth) {
            float size = depth * range(.32f, .95f);
            fern(c, x, 0, range(.38f, 2.76f), size, 1);
        }
        for (int i = 0; i < length * .8f; i++) {
            float d = random.nextFloat();
            paint.setColor(0x99efffff);
            c.drawCircle(range(0, length), d * d * depth * .83f, range(.35f, 1.45f), paint);
        }
        return bitmap;
    }

    private Bitmap rosette(float radius) {
        Bitmap bitmap = texture(radius, radius);
        Canvas c = new Canvas(bitmap);
        paint.setAlpha(255);
        paint.setShader(new RadialGradient(0, 0, radius,
                new int[]{0xfff7ffff, 0xbeafe8ff, 0x5885d4fa, 0x0097d9ff},
                new float[]{0, .27f, .59f, 1}, Shader.TileMode.CLAMP));
        c.drawPaint(paint);
        paint.setShader(null);
        for (int i = 0; i < 8; i++) {
            float angle = .08f + i * .2f + range(-.04f, .04f);
            fern(c, 0, 0, angle, radius * range(.55f, .98f), 2);
        }
        for (int i = 0; i < 220; i++) {
            float x = range(0, radius);
            float y = range(0, radius);
            if (x * x + y * y > radius * radius * .9f) continue;
            paint.setColor(0xb8f4ffff);
            c.drawCircle(x, y, range(.4f, 1.5f), paint);
            if (i % 17 == 0) {
                float r = radius * range(.013f, .035f);
                paint.setStrokeWidth(1);
                c.drawLine(x - r, y, x + r, y, paint);
                c.drawLine(x, y - r, x, y + r, paint);
            }
        }
        return bitmap;
    }

    private void fern(Canvas c, float x, float y, float angle, float length, int depth) {
        float dx = length * (float) Math.cos(angle);
        float dy = length * (float) Math.sin(angle);
        if (depth > 0) {
            paint.setColor(0x5681cdf9);
            paint.setStrokeWidth(length * .052f);
            c.drawLine(x, y, x + dx, y + dy, paint);
        }
        paint.setColor(depth == 0 ? 0x99deffff : 0xd0f3ffff);
        paint.setStrokeWidth(Math.max(.7f, length * .017f));
        c.drawLine(x, y, x + dx, y + dy, paint);
        if (depth == 0 || length < 9) return;
        for (float t = .16f; t < .94f; t += range(.075f, .15f)) {
            float branch = length * (1 - t) * range(.35f, .6f);
            for (int side = -1; side <= 1; side += 2) {
                fern(c, x + dx * t, y + dy * t, angle + side * range(.76f, 1.06f),
                        branch * range(.78f, 1.12f), depth - 1);
            }
        }
    }

    private float range(float low, float high) {
        return low + (high - low) * random.nextFloat();
    }

    private static Bitmap texture(float w, float h) {
        return Bitmap.createBitmap((int) Math.ceil(w), (int) Math.ceil(h), Bitmap.Config.ARGB_8888);
    }
}
