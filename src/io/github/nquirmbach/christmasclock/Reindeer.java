package io.github.nquirmbach.christmasclock;

import android.graphics.Canvas;
import android.graphics.Rect;

final class Reindeer extends Figure {
    private static final int CHESTNUT = 0xff8b4227;
    private static final int CARAMEL = 0xffcc7840;
    private static final int MUZZLE = 0xffffdaa3;
    private final Sprite head = new Sprite(new Rect(-98, -132, 98, 110), 2.5f, this::drawHead);

    @Override void draw(Canvas c, int width, int height, float progress) {
        if (progress < .56f) {
            approach(c, width, height, progress / .56f);
        } else {
            peek(c, width, height, (progress - .56f) / .44f);
        }
    }

    private void approach(Canvas c, int w, int h, float t) {
        float u = Math.min(1, t / .8f);
        float v = 1 - u;
        float x = .485f * v * v * v + 3 * .755f * v * v * u + 3 * .225f * v * u * u + .51f * u * u * u;
        float y = .838f + .162f * u + .32f * ease((t - .8f) / .2f);
        float size = Math.min(h, w * 1.8f) * (.00016f + .00066f * t * t) * ease(t * 12);
        if (size <= 0) return;
        float stride = sin(15 * Math.PI * t);
        c.translate(w * x, h * y);
        c.scale(size, size);
        oval(c, 0x4d29435b, 0, 0, 77, 13);
        for (int side = -1; side <= 1; side += 2) {
            float step = side * stride;
            float foot = -9 - 16 * Math.max(0, step);
            line(c, CHESTNUT, 17, side * 24, -72, side * 28, foot);
            oval(c, DARK, side * 28, foot, 12, 9);
        }
        c.translate(4 * stride, -144 - 7 * Math.abs(stride));
        oval(c, COAT, 0, 67, 47, 54);
        oval(c, MUZZLE, 0, 72, 29, 44);
        c.rotate(5 * stride);
        face(c, 1, stride);
    }

    private void peek(Canvas c, int w, int h, float t) {
        float size = Math.min(w * .0039f, h * .00185f);
        float rise = ease(t / .28f) - ease((t - .77f) / .23f);
        float tilt = ease((t - .26f) / .13f) - ease((t - .59f) / .16f);
        c.translate(w * .5f + size * 12 * tilt, h + size * (155 - 214 * rise + 3 * sin(t * 18)));
        c.scale(size, size);
        c.rotate(-5 + 14 * tilt);
        float blink = Math.min(1, Math.abs(t - .5f) * 39);
        face(c, blink, sin(9 * t));
    }

    private void face(Canvas c, float blink, float glance) {
        for (int side = -1; side <= 1; side += 2) {
            c.save();
            c.scale(side, 1);
            c.rotate(4 * glance * side, 47, -37);
            path.rewind();
            path.moveTo(42, -42);
            path.quadTo(66, -78, 103, -65);
            path.quadTo(96, -21, 50, -28);
            fill(c, CHESTNUT);
            path.moveTo(51, -39);
            path.quadTo(70, -61, 92, -58);
            path.quadTo(81, -33, 51, -39);
            fill(c, 0xffef9b80);
            c.restore();
        }
        head.draw(c);
        for (int side = -1; side <= 1; side += 2) {
            int x = side * 31;
            if (blink < .16f) {
                curve(c, DARK, 3, x - 10, -5, x, 1, x + 10, -5);
            } else {
                oval(c, CREAM, x, -5, 13, 17 * blink);
                oval(c, DARK, x - side * 2 + glance * 3, -5, 10, 14 * blink);
                dot(c, 0xffffffff, x - 4 + glance * 3, -5 - 6 * blink, 3.5f * blink);
                dot(c, CREAM, x + 3 + glance * 3, -5 + 4 * blink, 1.5f * blink);
            }
        }
    }

    private void drawHead(Canvas c) {
        for (int side = -1; side <= 1; side += 2) {
            c.save();
            c.scale(side, 1);
            curve(c, ANTLER, 10, 29, -40, 30, -84, 78, -109);
            curve(c, ANTLER, 9, 47, -83, 37, -105, 44, -125);
            curve(c, ANTLER, 8, 60, -96, 77, -89, 90, -97);
            line(c, ANTLER, 7, 70, -103, 72, -119);
            line(c, ANTLER, 7, 42, -104, 29, -114);
            curve(c, 0xffa66840, 3, 31, -63, 40, -88, 69, -105);
            c.restore();
        }
        line(c, 0xff90283b, 20, 37, 50, 53, 93);
        line(c, RED, 22, 26, 48, 44, 96);
        line(c, GOLD, 5, 30, 90, 51, 81);
        oval(c, RED, 0, 49, 62, 18);
        oval(c, CHESTNUT, 0, -2, 70, 63);
        oval(c, CARAMEL, 0, -4, 68, 59);
        oval(c, COAT, 0, -29, 48, 34);
        for (int side = -1; side <= 1; side += 2) {
            int x = side * 31;
            oval(c, 0xffeb9954, x, -1, 22, 28);
            oval(c, 0xffea7854, side * 49, 14, 11, 6);
            curve(c, CHESTNUT, 4, x - 9, -29, x - 2, -35, x + 7, -31);
            dot(c, MUZZLE, side * 15, -43, 2.7f);
            dot(c, MUZZLE, side * 8, -35, 1.9f);
        }
        oval(c, MUZZLE, 0, 30, 46, 28);
        oval(c, CREAM, 0, 34, 36, 21);
        curve(c, DARK, 2.5f, -13, 36, 0, 48, 13, 36);
        oval(c, DARK, 0, 19, 26, 16);
        oval(c, 0xff694042, -4, 15, 20, 11);
        oval(c, 0xffffdcb1, -10, 10, 7, 3);
        dot(c, GOLD, 0, 64, 9);
        dot(c, CREAM, -3, 61, 3);
    }
}
