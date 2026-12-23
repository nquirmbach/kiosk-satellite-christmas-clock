package io.github.nquirmbach.christmasclock;

import android.graphics.Canvas;
import android.graphics.Paint;
import java.util.Random;

final class Snowfall {
    private static final float[] RADII = {3.9f, 1.1f, 1.6f, 2.1f, 2.9f, 1.4f, 1.9f, 1.3f};
    private static final int[] ALPHAS = {195, 95, 155, 109, 164, 128, 148, 86};
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Flake[] flakes;
    private final float[] points;
    private final float[] streaks;
    private final int normalCount;
    private final int width;
    private final int height;
    private final float unit;
    private long previous;

    Snowfall(int width, int height) {
        this.width = width;
        this.height = height;
        unit = Math.min(width, height) / 750f;
        paint.setColor(0xffecf7ff);
        paint.setStrokeCap(Paint.Cap.ROUND);
        Random random = new Random(2412);
        normalCount = Math.min(220, 72 + (int) (width * (long) height / 10000));
        flakes = new Flake[normalCount * 4];
        int batchSize = (flakes.length + RADII.length - 1) / RADII.length;
        points = new float[batchSize * 2];
        streaks = new float[batchSize * 4];
        for (int i = 0; i < flakes.length; i++) {
            flakes[i] = new Flake(random, RADII[i % RADII.length] > 2.4f);
        }
    }

    void draw(Canvas canvas, ClockLayout clock, long now, float wind) {
        float dt = Math.max(0, Math.min(100, now - previous)) / 1000f;
        previous = now;
        for (int group = 0; group < RADII.length; group++) {
            drawBatch(canvas, clock, dt, wind, group, normalCount, 1);
            if (wind != 0) {
                drawBatch(canvas, clock, dt, wind, normalCount + group, flakes.length, Math.abs(wind));
            }
        }
    }

    private void drawBatch(Canvas canvas, ClockLayout clock, float dt, float wind,
                           int start, int end, float opacity) {
        float margin = 45 * unit;
        float strength = Math.abs(wind);
        float trail = .024f * strength;
        float radius = RADII[start % RADII.length] * unit;
        int alpha = Math.round(ALPHAS[start % RADII.length] * opacity);
        int pointCount = 0;
        int streakCount = 0;
        paint.setStrokeWidth(radius * 1.6f);
        for (int i = start; i < end; i += RADII.length) {
            Flake flake = flakes[i];
            flake.phase += dt * (.72f + 3 * strength);
            float swirl = (float) Math.sin(flake.phase);
            float vx = unit * (5 + 13 * swirl) + wind * flake.speed * (9 + 3 * swirl);
            float vy = flake.speed * (1 + strength * (2 + 1.8f * swirl));
            flake.y += dt * vy;
            flake.x += dt * vx;
            if (flake.y > height + radius) flake.y = -radius;
            if (flake.x > width + radius) flake.x = -radius;
            if (flake.x < -radius) flake.x = width + radius;
            float distance = clock.textClearance(flake.x, flake.y);
            distance -= radius + trail * Math.max(Math.abs(vx), vy);
            if (distance <= 0) continue;
            boolean streak = strength > 0 && i % 3 == 0;
            if (distance < margin) {
                paint.setAlpha((int) (alpha * distance / margin));
                if (streak) canvas.drawLine(flake.x, flake.y, flake.x - vx * trail, flake.y - vy * trail, paint);
                else canvas.drawCircle(flake.x, flake.y, radius, paint);
            } else if (streak) {
                streaks[streakCount++] = flake.x;
                streaks[streakCount++] = flake.y;
                streaks[streakCount++] = flake.x - vx * trail;
                streaks[streakCount++] = flake.y - vy * trail;
            } else {
                points[pointCount++] = flake.x;
                points[pointCount++] = flake.y;
            }
        }
        paint.setAlpha(alpha);
        if (streakCount > 0) canvas.drawLines(streaks, 0, streakCount, paint);
        paint.setStrokeWidth(radius * 2);
        if (pointCount > 0) canvas.drawPoints(points, 0, pointCount, paint);
    }

    private final class Flake {
        float x, y, phase;
        final float speed;

        Flake(Random random, boolean near) {
            x = random.nextFloat() * width;
            y = random.nextFloat() * height;
            phase = random.nextFloat() * 6.28f;
            speed = unit * ((near ? 41 : 16) + random.nextFloat() * 21);
        }
    }
}
