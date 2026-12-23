package io.github.nquirmbach.christmasclock;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import java.util.Random;

final class WinterSky {
    private static final int SUNRISE = 7 * 60 + 15;
    private static final int SUNSET = 16 * 60 + 45;
    private static final int DAY_LENGTH = SUNSET - SUNRISE;
    private static final int NIGHT_LENGTH = 1440 - DAY_LENGTH;
    private static final int TWILIGHT_MINUTES = 45;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
    final boolean sun;
    final float light;
    final float x;
    final float y;

    WinterSky(int localMinute) {
        sun = localMinute >= SUNRISE && localMinute < SUNSET;
        float progress = sun ? (localMinute - SUNRISE) / (float) DAY_LENGTH
                : (localMinute - SUNSET + 1440) % 1440 / (float) NIGHT_LENGTH;
        x = 1.06f * progress - .03f;
        y = 146 - 83 * (float) Math.sin(progress * Math.PI);
        int fromHorizon = Math.min(localMinute - SUNRISE, SUNSET - localMinute);
        float t = Math.max(0, Math.min(1, .5f + fromHorizon / (2f * TWILIGHT_MINUTES)));
        light = t * t * (3 - 2 * t);
    }

    int tint(int night, int day) {
        return mix(night, day, light);
    }

    private static int mix(int a, int b, float amount) {
        if (amount == 0) return a;
        if (amount == 1) return b;
        float left = 1 - amount;
        return Color.argb(Math.round(Color.alpha(a) * left + Color.alpha(b) * amount),
                Math.round(Color.red(a) * left + Color.red(b) * amount),
                Math.round(Color.green(a) * left + Color.green(b) * amount),
                Math.round(Color.blue(a) * left + Color.blue(b) * amount));
    }

    private int skyColor(int night, int twilight, int day) {
        return light < .5f ? mix(night, twilight, 2 * light) : mix(twilight, day, 2 * light - 1);
    }

    void draw(Canvas canvas, float width) {
        int[] colors = {
                skyColor(0xff071633, 0xff514f8a, 0xff479bda),
                skyColor(0xff102c54, 0xffc594a5, 0xffa6defa),
                skyColor(0xff3e5889, 0xfff09c79, 0xffddf3ff),
                skyColor(0xffc58c99, 0xffffcd88, 0xfffff1dc),
                skyColor(0xffffcc9c, 0xffffe5b8, 0xfffff7ea)
        };
        paint.setShader(new LinearGradient(0, 0, 0, 810, colors,
                new float[]{0, .5f, .72f, .89f, 1}, Shader.TileMode.CLAMP));
        canvas.drawPaint(paint);
        paint.setShader(null);
        float cx = x * width;
        if (light < 1) stars(canvas, width, cx);
        float radius = Math.min(sun ? 38 : 30, width * .07f);
        canvas.save();
        canvas.translate(cx, y);
        canvas.scale(radius, radius);
        halo(canvas, sun ? 5 : 4, sun ? 0xbbfff1a9 : 0x5553bfff);
        if (sun) {
            paint.setColor(0x77fff5bf);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeWidth(.075f);
            for (int i = 0; i < 16; i++) {
                canvas.drawLine(0, 1.18f, 0, i % 2 == 0 ? 1.53f : 1.36f, paint);
                canvas.rotate(22.5f);
            }
            paint.setShader(new LinearGradient(0, -1, 0, 1, 0xfffffdea, 0xffffda76, Shader.TileMode.CLAMP));
            paint.setAlpha(255);
            canvas.drawCircle(0, 0, 1, paint);
            paint.setShader(null);
        } else {
            Path crescent = new Path();
            crescent.addCircle(0, 0, 1, Path.Direction.CW);
            Path shade = new Path();
            shade.addCircle(.4f, -.37f, .93f, Path.Direction.CW);
            crescent.op(shade, Path.Op.DIFFERENCE);
            paint.setColor(0xffffecc5);
            canvas.drawPath(crescent, paint);
        }
        canvas.restore();
    }

    private void stars(Canvas canvas, float width, float cx) {
        Random random = new Random(1224);
        paint.setColor(tint(0xaac8e9ff, 0x00c8e9ff));
        for (int i = 0; i < width * .11f; i++) {
            float sx = random.nextFloat() * width;
            float sy = random.nextFloat() * 562;
            float size = .45f + random.nextFloat();
            if (Math.abs(sx - width / 2) < Math.min(.47f * width, 530) && sy > 169) continue;
            if (Math.abs(sx - cx) < 40 && Math.abs(sy - y) < 40) continue;
            canvas.drawCircle(sx, sy, size, paint);
        }
        sparkle(canvas, width * .183f, 141, 7, cx);
        sparkle(canvas, width * .354f, 67, 4, cx);
        sparkle(canvas, width * .87f, 159, 5, cx);
    }

    private void sparkle(Canvas canvas, float sx, float sy, float size, float cx) {
        if (Math.abs(sx - cx) < 48 && Math.abs(sy - y) < 48) return;
        canvas.save();
        canvas.translate(sx, sy);
        halo(canvas, 3 * size, tint(0x90ffc85d, 0x00ffc85d));
        paint.setColor(tint(0xffffe5a3, 0x00ffe5a3));
        Path star = new Path();
        star.moveTo(0, -size);
        star.quadTo(0, 0, size, 0);
        star.quadTo(0, 0, 0, size);
        star.quadTo(0, 0, -size, 0);
        star.quadTo(0, 0, 0, -size);
        canvas.drawPath(star, paint);
        canvas.restore();
    }

    private void halo(Canvas canvas, float size, int color) {
        paint.setShader(new RadialGradient(0, 0, size, color, color & 0xffffff, Shader.TileMode.CLAMP));
        paint.setAlpha(255);
        canvas.drawCircle(0, 0, size, paint);
        paint.setShader(null);
    }
}
