package io.github.nquirmbach.christmasclock;

import android.graphics.Canvas;
import android.graphics.Rect;

final class ChristmasTrain extends Figure {
    private static final int GREEN = 0xff10594f;
    private static final int BRASS = 0xffdc8f36;
    private static final int WINE = 0xff93243a;
    static final float RAIL_Y = .955f;
    static final float PATH_LEFT = .373f;
    static final float SIGN_X = .51f;
    static final float SIGN_OFFSET = 14;
    private static final float START_MARGIN = 210;
    private static final float END_MARGIN = 360;
    private static final float FRONT = 90;
    private static final float REAR = 318;
    private Sprite body;

    static float scale(float width, float height) {
        return Math.min(width / 540f, height / 770f);
    }

    private static float travel(float width) {
        return width + START_MARGIN + END_MARGIN;
    }

    @Override void draw(Canvas c, int w, int h, float t) {
        if (t <= 0 || t >= 1) return;
        float unit = scale(w, h);
        float distance = travel(w / unit) * t;
        c.translate((distance - START_MARGIN) * unit, h * RAIL_Y);
        c.scale(unit, unit);
        if (body == null) body = new Sprite(new Rect(-340, -104, 198, 12), 1.5f, this::body);
        body.draw(c);
        wheel(c, -296, 11, distance);
        wheel(c, -224, 11, distance);
        wheel(c, -168, 11, distance);
        wheel(c, -96, 11, distance);
        wheel(c, -38, 19, distance);
        wheel(c, 6, 19, distance);
        wheel(c, 46, 12, distance);
        float crank = distance / 19;
        float x = 9 * sin(crank);
        float y = -19 - 9 * sin(crank + Math.PI / 2);
        line(c, CREAM, 4, x - 38, y, x + 6, y);
        steam(c, t);
    }

    private void body(Canvas c) {
        oval(c, 0x50334973, -105, 1, 232, 8);
        line(c, DARK, 6, -290, -20, 62, -20);
        carriage(c, -132, GREEN, false);
        carriage(c, -260, WINE, true);
        engine(c);
    }

    void drawCrossing(Canvas c, int w, int h, long elapsed, boolean reverse) {
        float unit = scale(w, h);
        float width = w / unit;
        float pivot = PATH_LEFT * width - 10;
        float sign = SIGN_X * width + SIGN_OFFSET;
        float msPerUnit = VillageVisitors.Visit.TRAIN.duration / travel(width);
        float arrival = (START_MARGIN + (reverse ? width - sign : pivot) - FRONT) * msPerUnit;
        float departure = (START_MARGIN + (reverse ? width - pivot : sign) + REAR) * msPerUnit;
        float closed = ease((elapsed - arrival + 2050) / 1600)
                - ease((elapsed - departure - 300) / 1600);
        float warningTime = elapsed - arrival + 2700;
        boolean lit = warningTime >= 0 && elapsed < departure + 1900 && warningTime % 900 < 500;

        c.save();
        c.translate(0, h * RAIL_Y);
        c.scale(unit, unit);
        c.save();
        c.translate(pivot, -14);
        oval(c, 0x55344962, 1, 35, 12, 3);
        box(c, DARK, -6, -5, 6, 35, 2);
        box(c, 0xffd49139, -4, 0, 4, 33, 1);
        line(c, CREAM, 3, -7, 35, 7, 35);
        c.rotate(-95 * (1 - closed));
        float length = sign - pivot - 14;
        box(c, DARK, -8, -4, length, 4, 1);
        box(c, CREAM, -7, -3, length - 1, 3, 1);
        for (float x = length - 11; x >= 4; x -= 21) box(c, RED, x, -3, x + 10, 3, 0);
        dot(c, DARK, 0, 0, 5);
        dot(c, GOLD, 0, 0, 2);
        c.restore();

        box(c, 0xff122139, sign - 7, -10, sign + 7, 6, 3);
        dot(c, lit ? 0xffff2d28 : 0xff762531, sign, -2, 4.8f);
        if (lit) {
            dot(c, 0x36ff4021, sign, -2, 11);
            dot(c, 0xffffc097, sign, -2, 2.4f);
        }
        c.restore();
    }

    private void carriage(Canvas c, int x, int color, boolean gifts) {
        c.save();
        c.translate(x, 0);
        if (gifts) {
            parcel(c, -36, -40, 28, 31, GREEN);
            parcel(c, -4, -40, 32, 42, RED);
            parcel(c, 30, -40, 32, 26, 0xff4761a0);
        } else {
            box(c, GREEN, -55, -72, 55, -27, 5);
            for (int i = -2; i <= 2; i++) window(c, 20 * i, -53);
            roof(c, 58, -72);
        }
        box(c, color, -55, -42, 55, -19, 4);
        line(c, BRASS, 3, -54, -41, 54, -41);
        line(c, DARK, 6, -55, -19, 55, -19);
        for (int i = -2; i <= 2; i++) {
            curve(c, 0xff103935, 4, i * 20 - 10, -38, i * 20, -26, i * 20 + 10, -38);
            dot(c, i % 2 == 0 ? GOLD : CREAM, i * 20, -31, 2.6f);
        }
        c.restore();
    }

    private void engine(Canvas c) {
        path.rewind();
        path.moveTo(73, -51);
        path.lineTo(195, -75);
        path.lineTo(195, -9);
        path.lineTo(73, -42);
        fill(c, 0x42fff2ac);
        box(c, RED, -60, -91, -3, -25, 4);
        window(c, -43, -68);
        window(c, -20, -68);
        c.save();
        c.translate(-32, 0);
        roof(c, 35, -91);
        c.restore();
        box(c, DARK, 37, -83, 54, -55, 3);
        box(c, BRASS, 32, -87, 59, -78, 2);
        box(c, DARK, 31, -92, 60, -85, 3);
        dot(c, BRASS, 13, -63, 10);
        box(c, GREEN, -4, -63, 70, -27, 11);
        for (int i = 5; i < 70; i += 28) line(c, GOLD, 4, i, -61, i, -30);
        dot(c, BRASS, 72, -46, 10);
        dot(c, CREAM, 73, -46, 7);
        dot(c, 0x52fff68c, 73, -46, 17);
        line(c, WINE, 12, -62, -24, 75, -24);
        line(c, GOLD, 3, -61, -29, 76, -29);
        for (int i = 0; i < 4; i++) line(c, RED, 4, 62 + 5 * i, -21, 68 + 6 * i, -6);
    }

    private void wheel(Canvas c, float x, float radius, float distance) {
        c.save();
        c.translate(x, -radius);
        c.rotate((float) Math.toDegrees(distance / radius));
        dot(c, DARK, 0, 0, radius);
        dot(c, WINE, 0, 0, radius - 3);
        for (int i = 0; i < 4; i++) {
            line(c, 0xfff5845c, 1.7f, 3 - radius, 0, radius - 3, 0);
            c.rotate(45);
        }
        dot(c, GOLD, 0, 0, 3.5f);
        c.restore();
    }

    private void window(Canvas c, int x, int y) {
        box(c, DARK, x - 9, y - 12, x + 9, y + 11, 4);
        box(c, GOLD, x - 7, y - 10, x + 7, y + 9, 3);
        line(c, CREAM, 3, x - 4, y - 7, x + 4, y - 7);
    }

    private void roof(Canvas c, int half, int y) {
        line(c, DARK, 10, -half, y, half, y);
        line(c, CREAM, 5, -half, y - 4, half, y - 4);
    }

    private void parcel(Canvas c, int x, int y, int w, int h, int color) {
        box(c, color, x - w / 2f, y - h, x + w / 2f, y, 2);
        line(c, GOLD, 5, x, y, x, y - h);
        line(c, GOLD, 3, x - w / 2f, y - h + 7, x + w / 2f, y - h + 7);
        for (int s = -1; s <= 1; s += 2) {
            curve(c, GOLD, 3, x, y - h, x + s * 10, y - h - 15, x + s * 9, y - h);
        }
    }

    private void steam(Canvas c, float t) {
        for (int i = 0; i < 7; i++) {
            float age = (t * 6 + i / 7f) % 1;
            int color = 0x00f8fcff | (int) (192 * (1 - age)) << 24;
            float x = 46 - 134 * age;
            float y = -94 - 69 * age + 4 * sin(16 * age);
            float radius = 5 + 17 * age;
            dot(c, color, x, y, radius);
            dot(c, color, x - radius, y - radius * .45f, radius * .7f);
        }
    }
}
