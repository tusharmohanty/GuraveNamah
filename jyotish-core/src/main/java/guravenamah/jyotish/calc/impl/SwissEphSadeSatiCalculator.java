package guravenamah.jyotish.calc.impl;

import guravenamah.ephemeris.Ayanamsa;
import guravenamah.ephemeris.SwissEph;
import guravenamah.jyotish.calc.SadeSatiCalculator;
import guravenamah.jyotish.life.SadeSati;
import guravenamah.jyotish.life.SadeSati.Phase;
import guravenamah.jyotish.model.Dasa;
import guravenamah.jyotish.model.Rashi;

import java.util.ArrayList;
import java.util.List;

/** Saturn from the Swiss Ephemeris, with the charts' Lahiri ayanamsa. */
public final class SwissEphSadeSatiCalculator implements SadeSatiCalculator {
    private static final int FLAGS = SwissEph.FLG_SWIEPH | SwissEph.FLG_SPEED | SwissEph.FLG_SIDEREAL;
    /** Faster than he ever moves, degrees a day: from d degrees inside a sign he cannot leave it within d / SPEED days. */
    private static final double SPEED = 0.15;
    /** Days: the shortest step near a border, and how closely a crossing is timed (under a minute). */
    private static final double MIN_STEP = 0.25, PRECISION = 0.0005;
    /** Days. Longer than one Sade Sati can last, retrogression included, and far less than the gap to the next. */
    private static final double MARGIN = 10 * 365.25, GAP = 5 * 365.25;

    private record Stay(int sign, double start, double end) {
    }

    @Override
    public List<SadeSati> between(Rashi moon, double fromJd, double toJd) {
        List<SadeSati> out = new ArrayList<>();
        List<Stay> group = new ArrayList<>();
        for (Stay s : stays(fromJd - MARGIN, toJd + MARGIN)) {
            int place = (s.sign - moon.ordinal() + 13) % 12;   // 0, 1, 2 for the 12th, 1st and 2nd from the Moon
            if (place > 2) continue;
            if (!group.isEmpty() && s.start - group.get(group.size() - 1).end > GAP) {
                add(out, group, moon, fromJd, toJd);
                group = new ArrayList<>();
            }
            group.add(s);
        }
        if (!group.isEmpty()) add(out, group, moon, fromJd, toJd);
        return List.copyOf(out);
    }

    private static void add(List<SadeSati> out, List<Stay> group, Rashi moon, double fromJd, double toJd) {
        double start = group.get(0).start, end = group.get(group.size() - 1).end;
        if (end <= fromJd || start >= toJd) return;
        out.add(new SadeSati(Dasa.toInstant(start), Dasa.toInstant(end), group.stream().map(s -> new Phase(
                moon.countTo(Rashi.values()[s.sign]), Rashi.values()[s.sign], Dasa.toInstant(s.start), Dasa.toInstant(s.end))).toList()));
    }

    /** His unbroken stays in one sign after another. */
    private static List<Stay> stays(double from, double to) {
        List<Stay> out = new ArrayList<>();
        double start = from, t = from, lon = saturn(t);
        while (t < to) {
            double in = lon % 30, next = t + Math.max(MIN_STEP, Math.min(in, 30 - in) / SPEED), nextLon = saturn(next);
            int sign = (int) (lon / 30);
            if ((int) (nextLon / 30) != sign) {
                double a = t, b = next;
                while (b - a > PRECISION) {
                    double mid = (a + b) / 2;
                    if ((int) (saturn(mid) / 30) == sign) a = mid;
                    else b = mid;
                }
                out.add(new Stay(sign, start, b));
                start = b;
            }
            t = next;
            lon = nextLon;
        }
        out.add(new Stay((int) (lon / 30), start, t));
        return out;
    }

    private static double saturn(double jd) {
        return SwissEph.calcUt(jd, SwissEph.SATURN, FLAGS, Ayanamsa.LAHIRI.sidMode)[0];
    }
}
