package io.github.nquirmbach.christmasclock;

import android.graphics.Canvas;

final class ShootingStars extends Figure {
    @Override void draw(Canvas c, int w, int h, float t) {
        meteor(c, w, h, t / .29f, .05f, .50f, .025f, 1);
        meteor(c, w, h, (t - .13f) / .21f, .49f, .39f, .046f, .65f);
        meteor(c, w, h, (t - .29f) / .34f, .16f, .72f, .014f, 1.28f);
        meteor(c, w, h, (t - .49f) / .26f, .08f, .45f, .045f, .72f);
        meteor(c, w, h, (t - .65f) / .35f, .38f, .52f, .02f, 1);
    }

    private void meteor(Canvas c, int w, int h, float t, float start, float span, float y, float size) {
        if (t <= 0 || t >= 1) return;
        float strength = ease(t * 6) * ease((1 - t) * 4);
        float unit = Math.min(w / 580f, h / 850f) * size;
        float x = (start + span * t) * w;
        float headY = (y + .087f * t) * h;
        int color = size < 1 ? 0x00aee7ff : 0x00ffdb8c;
        for (int i = 1; i <= 24; i++) {
            float f = i / 24f;
            float age = Math.min(t, .34f) * f;
            float sx = x - span * w * age;
            float sy = headY - .087f * h * age;
            float intensity = strength * (1 - f);
            int tint = color | (int) (225 * intensity) << 24;
            line(c, tint, unit * (3.7f - 3 * f), sx, sy, x, headY);
            float drift = 11 * unit * f * sin(i * 49 + t * 8);
            dot(c, tint, sx, sy + drift, unit * (.65f + sin(i * 4 + t * 22) * .55f));
        }
        float radius = unit * (5 + sin(19 * t)) * strength;
        dot(c, color | 0x24_00_00_00, x, headY, radius * 3);
        dot(c, color | 0x50_00_00_00, x, headY, radius * 1.6f);
        dot(c, CREAM, x, headY, radius * .78f);
        line(c, CREAM, radius * .32f, x - radius * 1.6f, headY, x + radius * 1.6f, headY);
        line(c, CREAM, radius * .32f, x, headY - radius * 1.6f, x, headY + radius * 1.6f);
    }
}
