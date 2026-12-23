package io.github.nquirmbach.christmasclock;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.hardware.display.DisplayManager;
import android.os.SystemClock;
import android.view.Display;
import android.view.View;
import java.util.Calendar;
import java.util.function.LongSupplier;
import me.jxl.kiosk.plugins.KsTheme;

final class ClockView extends View implements DisplayManager.DisplayListener {
    private static final long FRAME_MS = 67;
    private final DisplayManager displays;
    private final Runnable frame = this::invalidate;
    private final ClockLayout clock;
    private final LongSupplier wallTime;
    private final VillageVisitors visitors;
    private final Rect area = new Rect();
    private final RectF foregroundArea = new RectF();
    private final Paint filter = new Paint(Paint.FILTER_BITMAP_FLAG);
    private Bitmap landscape;
    private Bitmap foreground;
    private Snowfall snow;
    private EdgeFrost frost;
    private boolean running;
    private boolean disposed;
    private long minute = Long.MIN_VALUE;
    private int backgroundMinute = -1;

    ClockView(Context context, KsTheme theme, boolean showDate, boolean stacked) {
        this(context, theme, showDate, stacked, System::currentTimeMillis, new VillageVisitors());
    }

    ClockView(Context context, KsTheme theme, boolean showDate, boolean stacked,
              LongSupplier wallTime, VillageVisitors visitors) {
        super(context);
        this.wallTime = wallTime;
        this.visitors = visitors;
        displays = context.getSystemService(DisplayManager.class);
        clock = new ClockLayout(theme);
        configure(showDate, stacked);
    }

    void configure(boolean showDate, boolean stacked) {
        clock.configure(showDate, stacked);
        if (!area.isEmpty()) clock.resize(area.width(), area.height());
        minute = Long.MIN_VALUE;
        invalidate();
    }

    @Override protected void onSizeChanged(int w, int h, int oldWidth, int oldHeight) {
        if (disposed || w <= 0 || h <= 0) return;
        area.set(0, 0, w, h);
        clock.resize(w, h);
        landscape = WinterVillage.buffer(w, h);
        foreground = WinterVillage.foreground(landscape);
        foregroundArea.set(0, h - h * (float) foreground.getHeight() / landscape.getHeight(), w, h);
        minute = Long.MIN_VALUE;
        backgroundMinute = -1;
        snow = new Snowfall(w, h);
        frost = null;
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (!disposed) displays.registerDisplayListener(this, getHandler());
    }

    @Override public void onVisibilityAggregated(boolean visible) {
        super.onVisibilityAggregated(visible);
        setVisible(visible);
    }

    private void setVisible(boolean visible) {
        Display screen = displays.getDisplay(Display.DEFAULT_DISPLAY);
        running = !disposed && visible && screen != null && screen.getState() != Display.STATE_OFF;
        removeCallbacks(frame);
        visitors.pause();
        if (running) {
            minute = Long.MIN_VALUE;
            invalidate();
        }
    }

    @Override public void onDisplayChanged(int id) {
        if (id == Display.DEFAULT_DISPLAY) {
            setVisible(isShown() && getWindowVisibility() == VISIBLE);
        }
    }

    @Override public void onDisplayAdded(int id) {}
    @Override public void onDisplayRemoved(int id) {}

    @Override protected void onDraw(Canvas canvas) {
        drawScene(canvas, wallTime.getAsLong(), SystemClock.uptimeMillis());
        if (running) {
            removeCallbacks(frame);
            postDelayed(frame, FRAME_MS);
        }
    }

    void drawScene(Canvas canvas, long now, long uptime) {
        if (disposed || landscape == null) return;
        if (minute != now / 60000) {
            minute = now / 60000;
            Calendar local = Calendar.getInstance();
            local.setTimeInMillis(now);
            int localMinute = local.get(Calendar.HOUR_OF_DAY) * 60 + local.get(Calendar.MINUTE);
            if (backgroundMinute != localMinute) {
                WinterSky sky = new WinterSky(localMinute);
                visitors.setNight(sky.light == 0);
                WinterVillage.render(landscape, sky);
                backgroundMinute = localMinute;
            }
            clock.update(local.getTime(), getResources().getConfiguration().getLocales().get(0), landscape);
        }
        drawVillage(canvas, uptime);
        snow.draw(canvas, clock, uptime, visitors.wind());
        float ice = visitors.frost();
        if (ice > 0) {
            if (frost == null) frost = new EdgeFrost(area.width(), area.height());
            frost.draw(canvas, ice);
        }
        clock.draw(canvas);
    }

    void drawVillage(Canvas canvas, long uptime) {
        canvas.drawBitmap(landscape, null, area, filter);
        visitors.advance(uptime);
        boolean behindTrees = visitors.behindTrees();
        if (behindTrees) visitors.draw(canvas, area.width(), area.height());
        canvas.drawBitmap(foreground, null, foregroundArea, filter);
        visitors.drawCrossing(canvas, area.width(), area.height());
        if (!behindTrees) visitors.draw(canvas, area.width(), area.height());
    }

    @Override protected void onDetachedFromWindow() {
        pause();
        super.onDetachedFromWindow();
    }

    private void pause() {
        running = false;
        visitors.pause();
        removeCallbacks(frame);
        displays.unregisterDisplayListener(this);
    }

    void dispose() {
        disposed = true;
        pause();
        landscape = null;
        foreground = null;
        snow = null;
        frost = null;
    }
}
