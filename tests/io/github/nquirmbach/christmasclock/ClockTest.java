package io.github.nquirmbach.christmasclock;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Looper;
import android.view.Display;
import android.view.View;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Proxy;
import java.util.Calendar;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import me.jxl.kiosk.plugins.KsTheme;
import me.jxl.kiosk.plugins.OverlayFactory;
import me.jxl.kiosk.plugins.PluginHost;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 34, qualifiers = "de-rDE")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class ClockTest {
    private final ChristmasClockPlugin plugin = new ChristmasClockPlugin();
    private final long evening = new GregorianCalendar(2026, Calendar.DECEMBER, 23, 18, 42).getTimeInMillis();
    private OverlayFactory factory;
    private ClockView view;

    @Before public void create() {
        AtomicReference<OverlayFactory> published = new AtomicReference<>();
        PluginHost host = (PluginHost) Proxy.newProxyInstance(PluginHost.class.getClassLoader(),
                new Class<?>[]{PluginHost.class}, (proxy, method, args) -> {
                    assertEquals("publishScreensaverView", method.getName());
                    assertEquals(3, args.length);
                    assertEquals("village", args[0]);
                    published.set((OverlayFactory) args[2]);
                    return null;
                });
        plugin.start(host, Collections.emptyMap());
        factory = published.get();
        view = createView();
    }

    private ClockView createView() {
        Context context = RuntimeEnvironment.getApplication();
        return (ClockView) factory.create(context, theme());
    }

    private KsTheme theme() {
        return new KsTheme(true, 1, Collections.emptyMap(),
                weight -> Typeface.create("sans-serif", weight >= 600 ? Typeface.BOLD : Typeface.NORMAL));
    }

    private Bitmap draw(int width, int height, long millis, long uptime) {
        view.layout(0, 0, width, height);
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        view.drawScene(new Canvas(bitmap), millis, uptime);
        return bitmap;
    }

    private void configure(boolean showDate, boolean stacked) {
        Map<String, Object> settings = new HashMap<>();
        settings.put("showDate", showDate);
        settings.put("stacked", stacked);
        plugin.configure(settings);
        shadowOf(Looper.getMainLooper()).idle();
    }

    private static Bitmap crop(Bitmap image, int top, int height) {
        return Bitmap.createBitmap(image, 0, top, image.getWidth(), height);
    }

    private static int[] digitMask(Bitmap image, int top) {
        int[] mask = new int[350 * 240];
        image.getPixels(mask, 0, 350, 200, top, 350, 240);
        for (int i = 0; i < mask.length; i++) mask[i] = mask[i] == 0xfffff6e2 ? 1 : 0;
        return mask;
    }

    private static void preview(String name, Bitmap bitmap) throws IOException {
        try (FileOutputStream file = new FileOutputStream("target/" + name + ".png")) {
            assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, file));
        }
    }

    @Test public void dateSwitchKeepsDigitsFixedAndWorksOnNewViews() throws IOException {
        Bitmap plain = draw(750, 1334, evening, 1000);
        preview("panel", plain);
        configure(true, false);
        Bitmap withDate = draw(750, 1334, evening, 1000);
        assertTrue(crop(plain, 370, 210).sameAs(crop(withDate, 370, 210)));
        assertFalse(crop(plain, 590, 90).sameAs(crop(withDate, 590, 90)));
        factory.onDestroy(view);
        view = createView();
        assertTrue(withDate.sameAs(draw(750, 1334, evening, 1000)));
        configure(false, false);
        assertTrue(plain.sameAs(draw(750, 1334, evening, 1000)));
    }

    @Test public void stackedHoursStayAboveChangingMinutes() throws IOException {
        Bitmap single = draw(750, 1334, evening, 1000);
        configure(false, true);
        Bitmap stacked = draw(750, 1334, evening, 1000);
        preview("panel-stacked", stacked);
        Bitmap nextMinute = draw(750, 1334, evening + 60000, 1000);
        Bitmap nextHour = draw(750, 1334, evening + 3600000, 1000);
        assertArrayEquals(digitMask(stacked, 240), digitMask(nextMinute, 240));
        assertFalse(Arrays.equals(digitMask(stacked, 500), digitMask(nextMinute, 500)));
        assertFalse(Arrays.equals(digitMask(stacked, 240), digitMask(nextHour, 240)));
        assertArrayEquals(digitMask(stacked, 500), digitMask(nextHour, 500));
        configure(true, true);
        Bitmap withDate = draw(750, 1334, evening, 1000);
        Bitmap digitArea = Bitmap.createBitmap(stacked, 210, 240, 330, 490);
        assertTrue(digitArea.sameAs(Bitmap.createBitmap(withDate, 210, 240, 330, 490)));
        assertEquals(0xfff4debd, brightest(Bitmap.createBitmap(withDate, 180, 745, 390, 60)));
        factory.onDestroy(view);
        view = createView();
        assertTrue(withDate.sameAs(draw(750, 1334, evening, 1000)));
        preview("tablet-stacked", draw(1920, 1200, evening, 1000));
        configure(false, false);
        assertTrue(single.sameAs(draw(750, 1334, evening, 1000)));
    }

    @Test public void snowMovesButDoesNotCoverTheTime() throws IOException {
        configure(true, false);
        Bitmap first = draw(1920, 1200, evening, 1000);
        preview("tablet", first);
        Bitmap second = draw(1920, 1200, evening, 1070);
        assertFalse(first.sameAs(second));
        Bitmap center = Bitmap.createBitmap(first, 520, 290, 880, 230);
        assertTrue(center.sameAs(Bitmap.createBitmap(second, 520, 290, 880, 230)));
        assertEquals(0xfffff6e2, brightest(center));
    }

    private static int brightest(Bitmap image) {
        int brightest = 0xff000000;
        for (int y = 0; y < image.getHeight(); y += 3) {
            for (int x = 0; x < image.getWidth(); x += 3) {
                brightest = Math.max(brightest, image.getPixel(x, y));
            }
        }
        return brightest;
    }

    @Test public void midnightChangesTimeAndLocalizedDateInNarrowView() throws IOException {
        configure(true, false);
        long midnight = new GregorianCalendar(2026, Calendar.SEPTEMBER, 24, 0, 0).getTimeInMillis();
        Bitmap before = draw(360, 960, midnight - 1, 1000);
        Bitmap after = draw(360, 960, midnight, 1000);
        assertFalse(crop(before, 300, 100).sameAs(crop(after, 300, 100)));
        assertFalse(crop(before, 400, 50).sameAs(crop(after, 400, 50)));
        assertEquals(0xfffff6e2, brightest(crop(after, 300, 100)));
        preview("narrow", after);
    }

    @Test public void skyFollowsLocalTimeThroughSunsetAndMidnight() throws IOException {
        WinterSky morning = new WinterSky(9 * 60);
        WinterSky noon = new WinterSky(12 * 60);
        WinterSky afternoon = new WinterSky(15 * 60);
        assertTrue(morning.sun && noon.sun && afternoon.sun);
        assertTrue(morning.x < noon.x && afternoon.x > noon.x);
        assertTrue(morning.y > noon.y && afternoon.y > noon.y);
        WinterSky dusk = new WinterSky(16 * 60 + 45);
        assertTrue(dusk.light > 0 && dusk.light < 1);
        WinterSky midnight = new WinterSky(0);
        assertFalse(midnight.sun);
        assertEquals(0, midnight.light, 0);
        assertEquals(new WinterSky(1439).x, midnight.x, .002f);
        assertTrue(new WinterSky(21 * 60).x < midnight.x && new WinterSky(3 * 60).x > midnight.x);

        configure(true, true);
        long midday = new GregorianCalendar(2026, Calendar.DECEMBER, 23, 12, 0).getTimeInMillis();
        Bitmap day = draw(750, 1334, midday, 1000);
        Bitmap night = draw(750, 1334, evening, 1000);
        preview("daylight", day);
        preview("twilight", draw(750, 1334, midday + 285 * 60000L, 1000));
        assertTrue(Color.green(day.getPixel(10, 460)) > Color.green(night.getPixel(10, 460)) + 90);
        assertEquals(0xfffff6e2, brightest(crop(night, 300, 120)));
    }

    @Test public void eventsVaryWithoutRepeatsAndStarsOnlyAppearAtNight() {
        Random random = new Random(2412);
        VillageVisitors.Visit previous = null;
        for (boolean night : new boolean[]{true, false}) {
            EnumSet<VillageVisitors.Visit> seen = EnumSet.noneOf(VillageVisitors.Visit.class);
            for (int i = 0; i < 100; i++) {
                VillageVisitors.Visit next = VillageVisitors.Visit.choose(random, previous, night);
                assertNotEquals(previous, next);
                seen.add(next);
                previous = next;
            }
            EnumSet<VillageVisitors.Visit> expected = EnumSet.allOf(VillageVisitors.Visit.class);
            if (!night) expected.remove(VillageVisitors.Visit.SHOOTING_STARS);
            assertEquals(expected, seen);
        }
    }

    @Test public void visitorsPauseAndStayClearOfTimeAndDate() throws IOException {
        VillageVisitors visitors = new VillageVisitors();
        view = new ClockView(RuntimeEnvironment.getApplication(), theme(), true, true,
                System::currentTimeMillis, visitors);
        draw(750, 1334, evening, 0);
        Bitmap village = visitFrame(0);
        for (VillageVisitors.Visit visit : VillageVisitors.Visit.values()) {
            if (visit == VillageVisitors.Visit.BLIZZARD) continue;
            visitors.start(visit);
            assertTrue(village.sameAs(visitFrame(0)));
            int middle = visit.duration / 2;
            if (visit == VillageVisitors.Visit.REINDEER) {
                preview("approach", draw(750, 1334, evening, 4400));
                middle = 9600;
            } else if (visit == VillageVisitors.Visit.SNOWMAN) {
                middle = 8100;
            }
            Bitmap active = visitFrame(middle);
            preview(visit.name().toLowerCase(Locale.ROOT), draw(750, 1334, evening, middle));
            assertFalse(village.sameAs(active));
            assertTrue(crop(village, 243, 564).sameAs(crop(active, 243, 564)));
            visitors.pause();
            assertTrue(active.sameAs(visitFrame(middle + 30000)));
            assertTrue(village.sameAs(visitFrame(visit.duration + 30000)));
        }
    }

    @Test public void blizzardBuildsAndSubsidesWithoutObscuringClock() throws IOException {
        VillageVisitors visitors = new VillageVisitors();
        view = new ClockView(RuntimeEnvironment.getApplication(), theme(), true, true,
                System::currentTimeMillis, visitors);
        visitors.start(VillageVisitors.Visit.BLIZZARD);
        Bitmap calm = draw(750, 1334, evening, 0);
        assertEquals(0, visitors.wind(), 0);
        assertEquals(0, visitors.frost(), 0);
        int duration = VillageVisitors.Visit.BLIZZARD.duration;
        Bitmap forming = draw(750, 1334, evening, duration / 4);
        assertTrue(visitors.frost() > 0 && visitors.frost() < .5f);
        Bitmap storm = draw(750, 1334, evening, duration / 2);
        preview("blizzard", storm);
        assertTrue(Color.blue(forming.getPixel(2, 2)) > Color.blue(calm.getPixel(2, 2)));
        assertTrue(Color.blue(storm.getPixel(2, 2)) > Color.blue(forming.getPixel(2, 2)));
        float ice = visitors.frost();
        assertTrue(ice > .95f);
        float gust = visitors.wind();
        assertTrue(Math.abs(gust) > .6f);
        assertFalse(crop(calm, 0, 200).sameAs(crop(storm, 0, 200)));
        assertTrue(Bitmap.createBitmap(calm, 220, 272, 310, 440)
                .sameAs(Bitmap.createBitmap(storm, 220, 272, 310, 440)));
        assertTrue(Bitmap.createBitmap(calm, 210, 747, 330, 45)
                .sameAs(Bitmap.createBitmap(storm, 210, 747, 330, 45)));
        visitors.pause();
        int pause = 30000;
        visitors.advance(pause + duration / 2);
        assertEquals(gust, visitors.wind(), 0);
        assertEquals(ice, visitors.frost(), 0);
        visitors.advance(pause + duration - 1000);
        assertTrue(Math.abs(visitors.wind()) < .2f);
        assertTrue(visitors.frost() > 0 && visitors.frost() < .2f);
        visitors.advance(pause + duration);
        assertEquals(0, visitors.wind(), 0);
        assertEquals(0, visitors.frost(), 0);
    }

    @Test public void frostFramesAllFourEdgesAndLeavesCenterClearAfterRotation() throws IOException {
        VillageVisitors visitors = new VillageVisitors();
        view = new ClockView(RuntimeEnvironment.getApplication(), theme(), false, false,
                System::currentTimeMillis, visitors);
        visitors.start(VillageVisitors.Visit.BLIZZARD);
        long noon = new GregorianCalendar(2026, Calendar.DECEMBER, 23, 12, 0).getTimeInMillis();
        draw(750, 1334, noon, 0);
        int duration = VillageVisitors.Visit.BLIZZARD.duration;
        Bitmap storm = draw(1920, 1200, noon, duration / 2);
        preview("tablet-blizzard", storm);
        Bitmap clear = draw(1920, 1200, noon, duration);
        for (int x : new int[]{2, 1917}) {
            for (int y : new int[]{2, 1197}) {
                assertNotEquals(clear.getPixel(x, y), storm.getPixel(x, y));
            }
        }
        assertTrue(Bitmap.createBitmap(clear, 570, 320, 780, 190)
                .sameAs(Bitmap.createBitmap(storm, 570, 320, 780, 190)));
    }

    private Bitmap visitFrame(long uptime) {
        Bitmap frame = Bitmap.createBitmap(view.getWidth(), view.getHeight(), Bitmap.Config.ARGB_8888);
        view.drawVillage(new Canvas(frame), uptime);
        return frame;
    }

    @Test public void trainPassesBehindCrossingAndTrees() throws IOException {
        VillageVisitors visitors = new VillageVisitors();
        view = new ClockView(RuntimeEnvironment.getApplication(), theme(), true, true,
                System::currentTimeMillis, visitors);
        for (int width : new int[]{750, 1920}) {
            int height = width == 750 ? 1334 : 1200;
            visitors.start(VillageVisitors.Visit.TRAIN);
            draw(width, height, evening, 0);
            Bitmap before = visitFrame(0);
            Bitmap closed = visitFrame(5000);
            Bitmap blink = visitFrame(5450);
            Bitmap during = visitFrame(7000);
            float unit = ChristmasTrain.scale(width, height);
            int armX = (int) (.45f * width);
            int armY = (int) (height * ChristmasTrain.RAIL_Y - 14 * unit);
            assertNotEquals(before.getPixel(armX, armY), closed.getPixel(armX, armY));
            assertEquals(closed.getPixel(armX, armY), during.getPixel(armX, armY));
            int lampX = (int) (ChristmasTrain.SIGN_X * width + ChristmasTrain.SIGN_OFFSET * unit);
            int lampY = (int) (height * ChristmasTrain.RAIL_Y - 2 * unit);
            assertNotEquals(closed.getPixel(lampX, lampY), blink.getPixel(lampX, lampY));
            if (width == 1920) preview("tablet-train", draw(width, height, evening, 7000));
            int visibleSign = 0;
            int visibleTrees = 0;
            for (int y = (int) (height * .9f); y < height - 1; y++) {
                for (int x = 1; x < width - 1; x++) {
                    int color = before.getPixel(x, y);
                    if (color != 0xffd92e35 && color != 0xff0c1e39 && color != 0xff112846) continue;
                    if (before.getPixel(x - 1, y) != color || before.getPixel(x + 1, y) != color
                            || before.getPixel(x, y - 1) != color || before.getPixel(x, y + 1) != color) continue;
                    if (color == 0xffd92e35) visibleSign++;
                    else visibleTrees++;
                    assertEquals(color, during.getPixel(x, y));
                }
            }
            assertTrue(visibleSign > 0);
            assertTrue(visibleTrees > 0);
            assertTrue(before.sameAs(visitFrame(14000)));
        }
    }

    @Test public void destroyAndStopReleaseTheScene() {
        draw(400, 700, evening, 1000);
        factory.onDestroy(view);
        assertEquals(0, draw(400, 700, evening, 1000).getPixel(35, 35));
        view = createView();
        assertNotEquals(0, draw(400, 700, evening, 1000).getPixel(35, 35));
        plugin.stop();
        shadowOf(Looper.getMainLooper()).idle();
        assertEquals(0, draw(400, 700, evening, 1000).getPixel(35, 35));
    }

    @Test @Config(sdk = {24, 27, 34})
    public void framesStopWhenHiddenOrPoweredOffAndResumeOnWake() {
        try (ActivityController<Activity> activity = Robolectric.buildActivity(Activity.class).create()) {
            activity.get().setContentView(view);
            activity.start().resume().visible().windowFocusChanged(true);
            shadowOf(Looper.getMainLooper()).idleFor(50, TimeUnit.MILLISECONDS);
            Display display = view.getDisplay();
            assertTrue(view.isShown());
            assertEquals(View.VISIBLE, view.getWindowVisibility());
            assertNotEquals(Display.STATE_OFF, display.getState());
            assertFrameRequested(true);
            view.setVisibility(View.INVISIBLE);
            assertFrameRequested(false);
            view.setVisibility(View.VISIBLE);
            shadowOf(display).setState(Display.STATE_OFF);
            view.onDisplayChanged(display.getDisplayId());
            assertFrameRequested(false);
            shadowOf(display).setState(Display.STATE_ON);
            view.onDisplayChanged(display.getDisplayId());
            assertFrameRequested(true);
            factory.onDestroy(view);
            assertFrameRequested(false);
        }
    }

    private void assertFrameRequested(boolean expected) {
        view.draw(new Canvas(Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888)));
        shadowOf(view).clearWasInvalidated();
        shadowOf(Looper.getMainLooper()).idleFor(100, TimeUnit.MILLISECONDS);
        assertEquals(expected, shadowOf(view).wasInvalidated());
    }
}
