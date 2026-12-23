package io.github.nquirmbach.christmasclock;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.text.format.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import me.jxl.kiosk.plugins.KsTheme;

final class ClockLayout {
    private final Paint digits = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
    private final Paint date = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
    private final Rect bounds = new Rect();
    private float centerX;
    private float digitWidth;
    private float pairOffset;
    private float hourBaseline;
    private float minuteBaseline;
    private float dateSize;
    private float dateWidth;
    private float maxWidth;
    private float viewHeight;
    private int hourColor;
    private int minuteColor;
    private String time;
    private String day;
    private boolean showDate;
    private boolean stacked;

    ClockLayout(KsTheme theme) {
        digits.setTypeface(theme.typeface(600));
        digits.setTextAlign(Paint.Align.CENTER);
        date.setTypeface(theme.typeface(500));
        date.setTextAlign(Paint.Align.CENTER);
    }

    void configure(boolean showDate, boolean stacked) {
        this.showDate = showDate;
        this.stacked = stacked;
    }

    void resize(int width, int height) {
        viewHeight = height;
        centerX = width / 2f;
        maxWidth = width * .88f;
        digits.setTextSize(100);
        float digit = 0;
        for (char ch = '0'; ch <= '9'; ch++) {
            digit = Math.max(digit, digits.measureText(String.valueOf(ch)));
        }
        float colon = digits.measureText(":") + 5;
        float scale = stacked
                ? Math.min(width * .74f / (2 * digit), height * .00222f)
                : Math.min(maxWidth / (4 * digit + colon), height * .0033f);
        digitWidth = digit * scale;
        pairOffset = stacked ? 0 : digitWidth + colon * scale / 2;
        digits.setTextSize(scale * 100);
        digits.getTextBounds("08", 0, 2, bounds);
        float center = height * (width > height ? .336f : .366f);
        float rowOffset = stacked ? bounds.height() * .58f : 0;
        hourBaseline = center - bounds.exactCenterY() - rowOffset;
        minuteBaseline = center - bounds.exactCenterY() + rowOffset;
        dateSize = Math.min(width * .058f, height * (stacked ? .043f : .06f));
    }

    private boolean brightAt(Bitmap background, float y) {
        int row = (int) (background.getHeight() * y / viewHeight);
        return Color.luminance(background.getPixel(background.getWidth() / 2, row)) > .2f;
    }

    void update(Date now, Locale locale, Bitmap background) {
        hourColor = brightAt(background, hourBaseline + bounds.exactCenterY()) ? 0xff092745 : 0xfffff6e2;
        minuteColor = brightAt(background, minuteBaseline + bounds.exactCenterY()) ? 0xff092745 : 0xfffff6e2;
        time = new SimpleDateFormat("HH:mm", Locale.ROOT).format(now);
        day = null;
        if (showDate) {
            date.setColor(brightAt(background, minuteBaseline + dateSize) ? 0xff092745 : 0xfff4debd);
            String pattern = DateFormat.getBestDateTimePattern(locale, "EEEEdMMMM");
            day = new SimpleDateFormat(pattern, locale).format(now);
            date.setTextSize(dateSize);
            float length = date.measureText(day);
            if (length > maxWidth) date.setTextSize(dateSize * maxWidth / length);
            dateWidth = date.measureText(day);
        }
    }

    void draw(Canvas canvas) {
        digits.setColor(hourColor);
        drawPair(canvas, 0, centerX - pairOffset, hourBaseline);
        if (!stacked) canvas.drawText(":", centerX, hourBaseline, digits);
        digits.setColor(minuteColor);
        drawPair(canvas, 3, centerX + pairOffset, minuteBaseline);
        if (day != null) canvas.drawText(day, centerX, minuteBaseline + dateSize * 1.44f, date);
    }

    private void drawPair(Canvas canvas, int start, float x, float y) {
        canvas.drawText(time, start, start + 1, x - digitWidth / 2, y, digits);
        canvas.drawText(time, start + 1, start + 2, x + digitWidth / 2, y, digits);
    }

    float textClearance(float x, float y) {
        float dx = Math.abs(x - centerX);
        float dy = Math.max(hourBaseline + bounds.top - y, y - minuteBaseline - bounds.bottom);
        float distance = Math.max(dx - pairOffset - digitWidth, dy);
        if (day == null) return distance;
        float dateDy = Math.max(minuteBaseline - y, y - minuteBaseline - 1.7f * dateSize);
        return Math.min(distance, Math.max(dx - dateWidth / 2, dateDy));
    }
}
