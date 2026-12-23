package io.github.nquirmbach.christmasclock;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import java.util.Random;

final class WinterVillage {
    private static final int ICE = 0xffd9eafa;
    private static final int GOLD = 0xffffd17e;
    private static final int INK = 0xff112440;
    private final Canvas canvas;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
    private final Random random = new Random(1224);
    private final float w;
    private WinterSky sky;

    static Bitmap buffer(int width, int height) {
        double ratio = Math.min(1, 1440.0 / Math.max(width, height));
        return Bitmap.createBitmap(Math.max(1, (int) (width * ratio)),
                Math.max(1, (int) (height * ratio)), Bitmap.Config.ARGB_8888);
    }

    private WinterVillage(Bitmap bitmap, int fullHeight) {
        canvas = new Canvas(bitmap);
        w = 1000f * bitmap.getWidth() / fullHeight;
        canvas.translate(0, bitmap.getHeight() - fullHeight);
        canvas.scale(fullHeight / 1000f, fullHeight / 1000f);
        paint.setStrokeCap(Paint.Cap.ROUND);
    }

    static void render(Bitmap landscape, WinterSky sky) {
        WinterVillage village = new WinterVillage(landscape, landscape.getHeight());
        village.sky = sky;
        village.draw();
    }

    static Bitmap foreground(Bitmap landscape) {
        int height = landscape.getHeight();
        Bitmap trees = Bitmap.createBitmap(landscape.getWidth(), (int) Math.ceil(height * .4),
                Bitmap.Config.ARGB_8888);
        new WinterVillage(trees, height).drawForeground();
        return trees;
    }

    private void draw() {
        sky.draw(canvas, w);
        canvas.save();
        canvas.translate(0, 75);
        canvas.scale(1, .925f);
        hills();
        float scale = Math.min(1, w / 840);
        for (int i = 0; i < w / 72; i++) {
            float x = i * 72 + random.nextFloat() * 24;
            pine(x, 796, 60 + random.nextFloat() * 91, 0xff243f64);
        }
        slope(sky.tint(0xffa8c4e1, 0xfff8fcff), 766, 815, 751);
        for (int i = 0; i < w / 104; i++) {
            house(i * 104 + 20, 789 + 9 * random.nextFloat(), .38f + random.nextFloat() * .2f,
                    i % 2 == 0 ? 0xff705572 : 0xff3b5d79);
        }
        slope(sky.tint(0xff7699c4, 0xffc3e2f4), 810, 760, 821);
        church(w * .29f, 805, scale);
        house(w * .45f, 812, .83f * scale, 0xff995658);
        house(w * .89f, 813, .94f * scale, 0xff745473);
        slope(sky.tint(0xffb9d4ec, 0xffffffff), 787, 861, 780);
        slope(sky.tint(0xff8cafd6, 0xffe0f3ff), 811, 850, 797);
        slope(sky.tint(0xff688bb6, 0xffc8e6fc), 860, 940, 836);
        slope(sky.tint(0xff476993, 0xffa4cde9), 904, 1062, 866);
        path();
        if (w > 960) {
            house(w * .055f, 834, 1.17f, 0xff445e80);
            house(w * .616f, 827, .76f, 0xff34587b);
            house(w * .956f, 866, 1.34f, 0xff945259);
        }
        pine(w * .08f, 844, 228 * scale, 0xff193655);
        pine(w * .94f, 894, 258 * scale, 0xff1b3458);
        house(w * .21f, 871, 1.53f * scale, 0xff9c4950);
        tree(w * .739f, 891, Math.min(1, w / 657));
        lantern(w * .39f, 924, scale);
        lantern(w * .58f, 878, scale * .65f);
        canvas.restore();
        railway();
    }

    private void railway() {
        float unit = ChristmasTrain.scale(w, 1000);
        float width = w / unit;
        canvas.translate(0, ChristmasTrain.RAIL_Y * 1000);
        canvas.scale(unit, unit);
        box(0x48334973, 0, -9, width, 10);
        for (float x = 0; x < width + 22; x += 22) {
            float skew = 6 * (x / width - .5f);
            line(0xff56333a, x, -11, x + skew, 7, 9);
            line(0xff97604a, x, -12, x + skew, 5, 7);
            line(ICE, x - 3, -13, x + 3, -13, 3);
        }
        float left = ChristmasTrain.PATH_LEFT * width;
        float right = .47f * width;
        for (int i = 0; i < 6; i++) {
            float y = -17 + 5 * i;
            float edge = right + .006f * width * i;
            polygon(0xff684737, left, y, edge, y, edge + .006f * width, y + 5, left, y + 5);
            box(sky.tint(0xff9b7660, 0xffc89567), left, y, edge, y + 4);
            dot(left + 3, y + 2, .8f, INK);
            dot(edge - 3, y + 2, .8f, INK);
        }
        for (int y = -10; y <= 0; y += 10) {
            box(0xff22324b, 0, y, width, y + 5);
            box(0xffb6d3e3, 0, y, width, y + 1.6f);
        }
    }

    private void drawForeground() {
        float unit = ChristmasTrain.scale(w, 1000);
        canvas.save();
        canvas.translate(ChristmasTrain.SIGN_X * w + ChristmasTrain.SIGN_OFFSET * unit,
                ChristmasTrain.RAIL_Y * 1000 + 19 * unit);
        canvas.scale(unit, unit);
        oval(0x5c375278, -9, -2, 18, 3);
        line(INK, 0, 0, 0, -47, 5);
        line(0xff9faebe, -1, 0, -1, -47, 2);
        for (int side = -1; side <= 1; side += 2) {
            canvas.save();
            canvas.translate(0, -44);
            canvas.rotate(side * 45);
            box(INK, -18, -4, 18, 4);
            box(0xfffffbec, -17, -3, 17, 3);
            box(0xffd92e35, -17, -3, -10, 3);
            box(0xffd92e35, 10, -3, 17, 3);
            canvas.restore();
        }
        dot(0, -44, 1.4f, INK);
        oval(ICE, -7, -2, 8, 2);
        canvas.restore();
        canvas.translate(0, 75);
        canvas.scale(1, .925f);
        float scale = Math.min(1, w / 840);
        for (int side = 0; side < 2; side++) {
            canvas.save();
            if (side == 1) {
                canvas.translate(w, 0);
                canvas.scale(-1, 1);
            }
            pine(2, 1045, (side == 0 ? 410 : 321) * scale, INK);
            pine(92 * scale, 1035, 190 * scale, 0xff0c1e39);
            pine(166 * scale, 1052, 142 * scale, 0xff112846);
            canvas.restore();
        }
    }

    private void hills() {
        for (int layer = 0; layer < 2; layer++) {
            for (float x = -90; x < w + 200; x += 104 + random.nextFloat() * 112) {
                float edge = Math.min(1, Math.abs(x / w - .5f) * 2);
                float y = 661 - 120 * edge + 45 * layer + random.nextFloat() * 44;
                int color = layer == 0 ? sky.tint(0xff6275a3, 0xff9ac4df) : sky.tint(0xff364f79, 0xff5b8cb4);
                polygon(color, x - 282, y + 194, x - 70, y + 42, x - 44, y + 39,
                        x, y, x + 85, y + 62, x + 101, y + 57, x + 286, y + 210);
                polygon(sky.tint(layer == 0 ? 0xffb6b4d2 : 0xff8093b9, 0xfff5fbff), x - 95, y + 60, x - 70, y + 42,
                        x - 44, y + 39, x, y, x + 43, y + 32, x + 8, y + 19,
                        x - 3, y + 36, x - 5, y + 21, x - 43, y + 48, x - 61, y + 46);
            }
        }
        int forest = sky.tint(0xff294469, 0xff45768b);
        slope(forest, 669, 812, 675);
        for (float x = 0; x < w; x += 6 + random.nextFloat() * 7) {
            float y = 687 + 276 * (x / w) * (1 - x / w);
            float height = 16 + random.nextFloat() * 54;
            polygon(forest, x - 11, y, x, y - height, x + 11, y);
        }
    }

    private void slope(int color, float left, float center, float right) {
        Path path = new Path();
        path.moveTo(0, left);
        path.quadTo(w / 2, center, w, right);
        path.lineTo(w, 1000);
        path.lineTo(0, 1000);
        fill(path, color);
    }

    private void path() {
        Path trail = new Path();
        trail.moveTo(.48f * w, 824);
        trail.cubicTo(.73f * w, 873, .21f * w, 895, .43f * w, 1000);
        trail.lineTo(.59f * w, 1000);
        trail.cubicTo(.24f * w, 902, .78f * w, 870, .49f * w, 824);
        paint.setShader(new LinearGradient(0, 824, 0, 1000, sky.tint(0xfff0ded0, 0xfff6fbfd),
                sky.tint(0xff89a9cb, 0xffe1f3fc), Shader.TileMode.CLAMP));
        fill(trail, ICE);
        paint.setShader(null);
    }

    private void house(float x, float y, float size, int color) {
        canvas.save();
        canvas.translate(x, y);
        canvas.scale(size, size);
        oval(0x55364e75, -84, -7, 81, 9);
        box(color, -57, -55, 54, 0);
        box(0x800c1833, 3, -55, 54, 0);
        polygon(color, -57, -51, -27, -89, 4, -51);
        polygon(INK, -27, -89, 28, -89, 62, -49, 4, -49);
        polygon(0xffaac5e2, -27, -92, 30, -92, 63, -56, 2, -56);
        box(0xff713c4b, 19, -103, 30, -78);
        line(ICE, 18, -104, 31, -104, 5);
        line(ICE, -64, -51, -27, -93, 8);
        line(ICE, -27, -93, 8, -51, 8);
        line(ICE, 8, -55, 62, -55, 4);
        dot(-27, -59, 5, GOLD);
        for (int i = 0; i < 9; i++) {
            dot(9 + 6 * i, -48 + 3 * (float) Math.sin(i * .39), 1.45f, 0xffffdc94);
        }
        box(INK, -34, -29, -20, 0);
        dot(-24, -12, 1, GOLD);
        window(-45, -23);
        window(-9, -23);
        window(18, -24);
        window(39, -24);
        line(ICE, -38, 0, -16, 0, 3);
        canvas.restore();
    }

    private void window(float x, float y) {
        glow(x, y, 24, sky.tint(0x91ff963e, 0x12ff963e));
        box(0xff532e3b, x - 7, y - 10, x + 7, y + 10);
        box(sky.tint(GOLD, 0xfff4e3c7), x - 5, y - 8, x + 5, y + 8);
        line(0xff9c5334, x, y - 8, x, y + 8, 1);
        line(0xff9c5334, x - 5, y - 2, x + 5, y - 2, 1);
        line(ICE, x - 7, y + 10, x + 7, y + 10, 2);
    }

    private void church(float x, float y, float scale) {
        canvas.save();
        canvas.translate(x, y);
        canvas.scale(scale, scale);
        house(34, 0, 1.18f, 0xffb58e81);
        box(0xffd2c1af, -37, -142, 4, 0);
        box(0xff766b79, -5, -142, 4, 0);
        polygon(INK, -45, -139, -17, -237, 12, -139);
        polygon(ICE, -45, -139, -17, -237, -34, -139);
        line(ICE, -44, -140, 11, -140, 4);
        dot(-17, -237, 4, GOLD);
        window(-17, -114);
        window(-17, -64);
        canvas.restore();
    }

    private void tree(float x, float y, float scale) {
        canvas.save();
        canvas.translate(x, y);
        canvas.scale(scale, scale);
        oval(0x66425a7d, -124, -11, 133, 13);
        glow(0, -120, 224, sky.tint(0x5cffba58, 0x0affba58));
        box(INK, -7, -52, 7, 0);
        for (int i = 4; i >= 0; i--) {
            float top = -307 + 44 * i;
            float half = 42 + 17 * i;
            float base = -222 + 49 * i;
            Path bough = new Path();
            bough.moveTo(0, top);
            bough.quadTo(half * .46f, base - 29, half, base - 9);
            for (int j = 4; j > -4; j--) {
                float end = half * (j - 1) / 4;
                float edge = base - (j - 1) * (j - 1) * .56f;
                bough.quadTo(end + half / 10, edge + 8, end, edge);
            }
            bough.quadTo(-half * .46f, base - 29, 0, top);
            paint.setShader(new LinearGradient(0, top, 0, base, 0xff051f34, 0xff19615b, Shader.TileMode.CLAMP));
            fill(bough, ICE);
            paint.setShader(null);
            polygon(0xff9dc8d4, -half, base - 9, -half * .45f, base - 43,
                    -half * .55f, base - 30, -half * .43f, base - 32, -half * .8f, base - 12);
        }
        for (int row = 0; row < 5; row++) {
            float half = 21 + row * 14;
            int bulbs = 5 + 3 * row;
            for (int i = 0; i < bulbs; i++) {
                float u = 2f * i / (bulbs - 1) - 1;
                float py = -250 + row * 49 + (1 - u * u) * 12 + u * 4;
                glow(u * half, py, 14, 0xbaff9c35);
                dot(u * half, py, 2.7f, 0xffffe498);
                if (i % 3 == 1) dot(u * half, py + 11, 4.4f, i % 2 == 0 ? GOLD : 0xffea5353);
            }
        }
        star(0, -307, 22, 5);
        canvas.restore();
    }

    private void pine(float x, float y, float h, int color) {
        box(INK, x - .026f * h, y - h * .25f, x + .026f * h, y);
        for (int i = 4; i >= 0; i--) {
            float top = y - h + i * h * .15f;
            float half = h * (.105f + i * .061f);
            float base = top + h * (.223f + i * .023f);
            polygon(color, x, top, x + half, base, x + .58f * half, base - .022f * h,
                    x + .61f * half, base, x, base - .02f * h, x - .55f * half, base,
                    x - .5f * half, base - .034f * h, x - half, base);
            polygon(0xff486489, x, top, x - half, base,
                    x - half * .5f, base - h * .059f, x - half * .59f, base - h * .086f);
            polygon(0xff99b4d4, x - half, base, x, top,
                    x - half * .48f, base - h * .074f, x - half * .55f, base - h * .094f);
        }
    }

    private void lantern(float x, float y, float scale) {
        canvas.save();
        canvas.translate(x, y);
        canvas.scale(scale, scale);
        oval(0x70ffda9e, -29, -6, 29, 6);
        line(INK, 0, 0, 0, -62, 5);
        glow(0, -70, 65, 0xabffaf54);
        box(INK, -9, -81, 9, -59);
        box(0xffffe4a1, -6, -78, 6, -62);
        polygon(INK, -13, -80, 0, -92, 13, -80);
        line(ICE, -12, -81, 0, -92, 3);
        canvas.restore();
    }

    private void star(float x, float y, float radius, int tips) {
        glow(x, y, radius * 3, 0x90ffc85d);
        Path path = new Path();
        path.moveTo(x, y - radius);
        for (int i = 1; i < tips * 2; i++) {
            double a = Math.PI * i / tips;
            float r = i % 2 == 0 ? radius : radius * .39f;
            path.lineTo(x + (float) Math.sin(a) * r, y - (float) Math.cos(a) * r);
        }
        fill(path, 0xffffe5a3);
    }

    private void glow(float x, float y, float r, int color) {
        paint.setShader(new RadialGradient(x, y, r, color, color & 0xffffff, Shader.TileMode.CLAMP));
        paint.setAlpha(255);
        canvas.drawCircle(x, y, r, paint);
        paint.setShader(null);
    }

    private void dot(float x, float y, float radius, int color) {
        paint.setColor(color);
        canvas.drawCircle(x, y, radius, paint);
    }

    private void polygon(int color, float... points) {
        Path path = new Path();
        path.moveTo(points[0], points[1]);
        for (int i = 2; i < points.length; i += 2) path.lineTo(points[i], points[i + 1]);
        fill(path, color);
    }

    private void fill(Path path, int color) {
        path.close();
        paint.setColor(color);
        canvas.drawPath(path, paint);
    }

    private void line(int color, float x, float y, float endX, float endY, float thickness) {
        paint.setColor(color);
        paint.setStrokeWidth(thickness);
        canvas.drawLine(x, y, endX, endY, paint);
    }

    private void box(int color, float left, float top, float right, float bottom) {
        paint.setColor(color);
        canvas.drawRect(left, top, right, bottom, paint);
    }

    private void oval(int color, float left, float top, float right, float bottom) {
        paint.setColor(color);
        canvas.drawOval(left, top, right, bottom, paint);
    }
}
