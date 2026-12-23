package io.github.nquirmbach.christmasclock;

import android.graphics.Canvas;

final class Sleigh extends Figure {
    @Override void draw(Canvas c, int w, int h, float t) {
        float unit = Math.min(w / 540f, h / 1130f);
        float x = (w + 470 * unit) * t - 175 * unit;
        float y = h * (.098f + .02f * sin(t * 8.5) + .004f * sin(t * 41));
        c.translate(x, y);
        c.scale(unit, unit);
        c.rotate(4 * sin(t * 10));
        for (int i = 0; i < 19; i++) {
            float age = (t * 8 + i / 19f) % 1;
            float sx = -132 - 140 * age;
            float sy = 22 + age * 26 * sin(i * 2.6 + t * 9);
            float radius = (1 - age) * (2 + sin(t * 40 + i));
            line(c, GOLD, radius, sx, sy - radius, sx, sy + radius);
            line(c, CREAM, radius, sx - radius, sy, sx + radius, sy);
        }
        curve(c, 0xfff6c66b, 1.6f, -60, -8, -12, 27, 33, -4);
        curve(c, 0xfff6c66b, 1.6f, 33, -4, 78, 22, 122, -9);
        flyer(c, 14, 0, t * 52);
        flyer(c, 103, -5, t * 52 + 2);
        c.translate(-92, 0);
        santa(c, t);
    }

    private void flyer(Canvas c, int x, int y, float phase) {
        c.save();
        float stride = sin(phase);
        c.translate(x, y + 4 * stride);
        float reach = 8 * stride;
        for (int s = -1; s <= 1; s += 2) {
            line(c, ANTLER, 5, -15, 4, -24 + reach * s, 16 + 3 * s);
            line(c, ANTLER, 5, -24 + reach * s, 16 + 3 * s, -35 + reach * s, 17 + 5 * s);
            line(c, ANTLER, 5, 13, 3, 23 + reach * s, 12 + 4 * s);
            line(c, ANTLER, 4, 23 + reach * s, 12 + 4 * s, 26 + reach * s, 20 + 4 * s);
            dot(c, DARK, 26 + reach * s, 20 + 4 * s, 3);
            dot(c, DARK, -35 + reach * s, 17 + 5 * s, 3);
        }
        line(c, CREAM, 7, -19, -1, -27, -7);
        oval(c, COAT, 0, 0, 24, 12);
        oval(c, 0xffffd69c, 2, 7, 15, 5);
        line(c, COAT, 15, 14, 0, 25, -18);
        line(c, RED, 5, 14, -14, 26, -7);
        dot(c, GOLD, 25, -4, 3.6f);
        curve(c, ANTLER, 4, 24, -21, 6, -27, 7, -42);
        line(c, ANTLER, 3, 11, -30, 17, -42);
        line(c, ANTLER, 3, 8, -35, -2, -39);
        line(c, COAT, 6, 20, -19, 10, -24);
        oval(c, COAT, 27, -20, 12, 9);
        oval(c, CREAM, 35, -16, 7, 5);
        dot(c, DARK, 28, -22, 2.2f);
        dot(c, DARK, 41, -18, 3.5f);
        c.restore();
    }

    private void santa(Canvas c, float t) {
        oval(c, 0xff29705a, -34, -4, 27, 24);
        line(c, 0xff29705a, 13, -26, -22, -37, -36);
        line(c, GOLD, 4, -38, -26, -24, -33);
        oval(c, RED, 3, 0, 26, 23);
        line(c, DARK, 8, -12, 1, 26, 1);
        line(c, GOLD, 6, 16, -2, 16, 4);
        c.save();
        c.rotate(19 * sin(t * 44), -12, -12);
        line(c, RED, 13, -11, -7, -20, -30);
        line(c, CREAM, 6, -26, -27, -15, -33);
        dot(c, 0xff287365, -22, -37, 7);
        c.restore();
        dot(c, CREAM, 7, -24, 19);
        oval(c, 0xffffb388, 13, -24, 14, 12);
        oval(c, CREAM, 14, -13, 15, 12);
        dot(c, DARK, 17, -27, 2);
        dot(c, 0xffeb7963, 26, -22, 4);
        path.rewind();
        path.moveTo(-12, -33);
        path.quadTo(-17, -59, 25, -37);
        path.lineTo(26, -32);
        fill(c, RED);
        dot(c, CREAM, -13, -40, 6);
        line(c, CREAM, 7, -8, -34, 25, -34);
        line(c, GOLD, 4, -35, 28, -35, 39);
        line(c, GOLD, 4, 26, 28, 26, 39);
        curve(c, GOLD, 4, -58, 39, 83, 44, 65, 19);
        path.rewind();
        path.moveTo(-65, -10);
        path.cubicTo(-24, -6, 0, 24, 56, 1);
        path.quadTo(52, 31, 28, 31);
        path.lineTo(-35, 31);
        path.quadTo(-54, 31, -65, -10);
        fill(c, 0xffad2038);
        curve(c, GOLD, 4, -64, -9, 14, 17, 55, 1);
        curve(c, GOLD, 4, 55, 1, 68, -11, 52, -9);
        dot(c, GOLD, 0, 19, 5);
        dot(c, CREAM, 0, 19, 2);
    }
}
