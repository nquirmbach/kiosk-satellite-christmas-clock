package io.github.nquirmbach.christmasclock;

import android.graphics.Canvas;

final class Snowman extends Figure {
    private static final int SNOW = 0xfff8fcff;
    private static final int SHADE = 0xffa0c4dd;
    private static final int PINE = 0xff136050;

    @Override void draw(Canvas c, int w, int h, float t) {
        if (t <= 0) return;
        float unit = Math.min(w / 386f, h / 900f);
        float exit = ease((t - .83f) / .17f);
        c.translate(w * .51f, h * .974f + unit * 278 * exit);
        c.scale(unit, unit);
        float travel = w / unit * .56f + 70;
        float base = ease(t / .22f);
        float middle = ease((t - .16f) / .22f);
        float head = ease((t - .32f) / .2f);
        float wave = sin(Math.PI * ease((t - .56f) / .26f)) * sin(t * 79);
        oval(c, 0x50374e79, (base - 1) * travel, 0, 83, 10);
        ball(c, (base - 1) * travel, -45, 57, base * 460);
        if (middle > 0) {
            float y = -40 - 73 * middle - 75 * sin(middle * Math.PI);
            ball(c, (1 - middle) * travel, y, 45, -middle * 520);
        }
        if (head <= 0) return;
        float arms = ease((t - .46f) / .09f);
        if (arms > 0) {
            arm(c, -1, arms, 0);
            arm(c, 1, arms, wave);
            for (int i = 0; i < 3; i++) dot(c, DARK, 0, -117 + 17 * i, 4.8f * arms);
        }
        c.translate((head - 1) * travel, -34 - 139 * head - 67 * sin(head * Math.PI));
        c.rotate((head - 1) * 360 + 4 * wave);
        ball(c, 0, 0, 36, 0);
        if (arms <= 0) return;
        c.scale(arms, arms);
        scarf(c, t);
        float blink = Math.min(1, Math.abs(t - .71f) * 120);
        for (int side = -1; side <= 1; side += 2) {
            oval(c, DARK, 13 * side, -6, 4, 1 + 4 * blink);
            oval(c, 0xfff1a29c, 23 * side, 6, 6, 3.8f);
            dot(c, DARK, 8 * side, 16, 2);
            dot(c, DARK, 14 * side, 12, 2);
        }
        dot(c, DARK, 0, 17, 2);
        path.rewind();
        path.moveTo(-3, -1);
        path.lineTo(24, 4);
        path.lineTo(-3, 9);
        fill(c, 0xffe96821);
        line(c, 0xffffac32, 3, -3, 1, 10, 3);
        float hat = ease((t - .5f) / .12f);
        if (hat > 0) {
            c.translate(0, -28 - (1 - hat) * 48);
            c.rotate(-10 + 70 * (1 - hat));
            c.scale(hat, hat);
            box(c, DARK, -24, -45, 24, 1, 5);
            box(c, RED, -24, -17, 24, -6, 2);
            line(c, DARK, 9, -35, 0, 35, 0);
            line(c, SNOW, 4, -22, -45, 22, -45);
            oval(c, PINE, 23, -22, 4, 9);
            oval(c, PINE, 29, -14, 9, 4);
            dot(c, 0xffff4c3e, 22, -13, 4);
        }
    }

    private void ball(Canvas c, float x, float y, float radius, float rotation) {
        dot(c, SHADE, x, y, radius);
        dot(c, SNOW, x - radius * .06f, y - radius * .1f, radius * .9f);
        c.save();
        c.translate(x, y);
        c.rotate(rotation);
        for (int i = 0; i < 4; i++) {
            dot(c, 0xffcce3f4, radius * .72f, 0, 1.8f);
            c.rotate(19);
        }
        c.restore();
    }

    private void arm(Canvas c, int side, float size, float wave) {
        c.save();
        c.translate(34 * side, -114);
        c.scale(side * size, size);
        c.rotate(23 * wave + (side < 0 ? 33 : -16));
        line(c, ANTLER, 6, 0, 0, 38, -20);
        line(c, ANTLER, 5, 38, -20, 60, -49);
        line(c, ANTLER, 4, 49, -34, 49, -50);
        line(c, ANTLER, 4, 45, -29, 65, -32);
        c.restore();
    }

    private void scarf(Canvas c, float t) {
        c.save();
        c.translate(-18, 32);
        c.rotate(18 + 7 * sin(38 * t));
        line(c, RED, 15, 0, 0, 0, 43);
        for (int i = 0; i < 3; i++) line(c, CREAM, 4, -6, 13 + 12 * i, 6, 13 + 12 * i);
        c.restore();
        curve(c, RED, 15, -31, 25, 0, 39, 31, 25);
        line(c, CREAM, 4, 13, 25, 16, 36);
        line(c, CREAM, 4, 22, 23, 25, 34);
    }
}
