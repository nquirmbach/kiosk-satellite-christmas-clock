package io.github.nquirmbach.christmasclock;

import android.graphics.Canvas;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

final class VillageVisitors {
    enum Visit {
        SLEIGH(10500),
        REINDEER(12500),
        TRAIN(14000),
        SNOWMAN(12000),
        SHOOTING_STARS(7800),
        BLIZZARD(14000);

        final int duration;

        Visit(int duration) {
            this.duration = duration;
        }

        static Visit choose(Random random, Visit last, boolean night) {
            List<Visit> options = new ArrayList<>(Arrays.asList(values()));
            options.remove(last);
            if (!night) options.remove(SHOOTING_STARS);
            return options.get(random.nextInt(options.size()));
        }
    }

    private final Random random = new Random();
    private final ChristmasTrain train = new ChristmasTrain();
    private long previous = -1;
    private long elapsed = -(15000 + random.nextInt(20001));
    private Visit visit;
    private Visit last;
    private Figure figure;
    private boolean night;
    private boolean reverse;

    void setNight(boolean night) {
        this.night = night;
    }

    void pause() {
        previous = -1;
    }

    void start(Visit next) {
        visit = next;
        switch (visit) {
            case SLEIGH: figure = new Sleigh(); break;
            case REINDEER: figure = new Reindeer(); break;
            case TRAIN: figure = train; break;
            case SNOWMAN: figure = new Snowman(); break;
            case SHOOTING_STARS: figure = new ShootingStars(); break;
            case BLIZZARD: figure = null; break;
        }
        reverse = visit != Visit.REINDEER && random.nextBoolean();
        elapsed = 0;
        pause();
    }

    void advance(long uptime) {
        if (previous >= 0) elapsed += Math.max(0, uptime - previous);
        previous = uptime;
        if (elapsed < 0) return;
        if (visit == null) start(Visit.choose(random, last, night));
        if (elapsed >= visit.duration) {
            last = visit;
            visit = null;
            figure = null;
            elapsed = -(50000 + random.nextInt(60001));
        }
    }

    boolean behindTrees() {
        return visit == Visit.TRAIN;
    }

    void drawCrossing(Canvas canvas, int width, int height) {
        train.drawCrossing(canvas, width, height, visit == Visit.TRAIN ? elapsed : 0, reverse);
    }

    float wind() {
        if (visit != Visit.BLIZZARD) return 0;
        float t = (float) elapsed / visit.duration;
        float strength = Figure.ease(t / .24f) * Figure.ease((1 - t) / .29f);
        float gust = .84f + .16f * Figure.sin(t * 31);
        return (reverse ? -1 : 1) * strength * gust;
    }

    float frost() {
        if (visit != Visit.BLIZZARD) return 0;
        float t = (float) elapsed / visit.duration;
        return Figure.ease((t - .06f) / .45f) * Figure.ease((1 - t) / .34f);
    }

    void draw(Canvas canvas, int width, int height) {
        if (figure == null) return;
        float progress = (float) elapsed / visit.duration;
        canvas.save();
        if (reverse) {
            canvas.translate(width, 0);
            canvas.scale(-1, 1);
        }
        figure.draw(canvas, width, height, progress);
        canvas.restore();
    }
}
