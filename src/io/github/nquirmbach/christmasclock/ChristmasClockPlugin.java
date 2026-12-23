package io.github.nquirmbach.christmasclock;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import me.jxl.kiosk.plugins.KioskPlugin;
import me.jxl.kiosk.plugins.KsTheme;
import me.jxl.kiosk.plugins.OverlayFactory;
import me.jxl.kiosk.plugins.PluginHost;

public final class ChristmasClockPlugin implements KioskPlugin {
    private final Handler main = new Handler(Looper.getMainLooper());
    private final Set<ClockView> views = new HashSet<>();
    private volatile boolean showDate;
    private volatile boolean stacked;
    private volatile boolean stopped;

    private void readSettings(Map<String, Object> settings) {
        showDate = Boolean.TRUE.equals(settings.get("showDate"));
        stacked = Boolean.TRUE.equals(settings.get("stacked"));
    }

    @Override public void start(PluginHost host, Map<String, Object> settings) {
        stopped = false;
        readSettings(settings);
        try {
            host.publishScreensaverView("village", "Winter Village", new OverlayFactory() {
                @Override public View create(Context context, KsTheme theme) {
                    ClockView view = new ClockView(context, theme, showDate, stacked);
                    if (stopped) view.dispose();
                    else views.add(view);
                    return view;
                }

                @Override public void onDestroy(View view) {
                    if (views.remove(view)) ((ClockView) view).dispose();
                }
            });
        } catch (UnsupportedOperationException | LinkageError unsupported) {
            host.log("Christmas Clock requires Kiosk Satellite 2026.10.35 or newer.");
        }
    }

    @Override public void configure(Map<String, Object> settings) {
        readSettings(settings);
        main.post(() -> {
            for (ClockView view : views) view.configure(showDate, stacked);
        });
    }

    @Override public void stop() {
        stopped = true;
        main.removeCallbacksAndMessages(null);
        main.post(() -> {
            for (ClockView view : views) view.dispose();
            views.clear();
        });
    }

    @Override public void execute(String command, Map<String, Object> arguments) {}
    @Override public void onEvent(String event, Map<String, Object> payload) {}
}
