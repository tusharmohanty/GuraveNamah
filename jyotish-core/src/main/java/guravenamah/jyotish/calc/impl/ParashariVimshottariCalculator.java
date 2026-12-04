package guravenamah.jyotish.calc.impl;

import guravenamah.jyotish.calc.VimshottariCalculator;
import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Dasa;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.Nakshatra;
import guravenamah.jyotish.model.Vimshottari;

import java.util.ArrayList;
import java.util.List;

/**
 * BPHS ch. 46 vv. 12-16: the birth dasha is the Moon's nakshatra lord; its expired part is the Moon's traversed
 * fraction of the nakshatra times the lord's years. Santhanam's note gives the same from the Moon's longitude.
 * Sub-periods divide each period in the same order, starting from its own lord, in proportion to the years.
 */
public final class ParashariVimshottariCalculator implements VimshottariCalculator {
    /** Order and years (ch. 46 v. 15), starting from Ketu as the nakshatra lords do. */
    public static final Graha[] ORDER = {Graha.KETU, Graha.VENUS, Graha.SUN, Graha.MOON, Graha.MARS, Graha.RAHU,
            Graha.JUPITER, Graha.SATURN, Graha.MERCURY};
    public static final double TOTAL = 120;

    /** [VARIANT] Julian year. Others use 365.2425 (Gregorian), 365.2564 (sidereal) or 360 (savana). */
    public static final double JULIAN_YEAR = 365.25;

    private final double yearDays;

    public ParashariVimshottariCalculator() {
        this(JULIAN_YEAR);
    }

    public ParashariVimshottariCalculator(double yearDays) {
        this.yearDays = yearDays;
    }

    public static double years(Graha g) {
        return switch (g) {
            case KETU -> 7; case VENUS -> 20; case SUN -> 6; case MOON -> 10; case MARS -> 7; case RAHU -> 18;
            case JUPITER -> 16; case SATURN -> 19; case MERCURY -> 17;
        };
    }

    @Override
    public Vimshottari vimshottari(Chart chart, int depth) {
        double jd = chart.julianDayUt();
        if (Double.isNaN(jd)) throw new IllegalArgumentException("dasha dates need a timed chart");
        double moon = chart.position(Graha.MOON).longitude().degrees();
        Nakshatra n = chart.position(Graha.MOON).longitude().nakshatra();
        double elapsed = (moon - n.start()) / Nakshatra.SPAN;
        Graha lord = n.lord();
        double lordYears = years(lord);
        double balance = lordYears * (1 - elapsed);
        double start = jd - lordYears * elapsed * yearDays;

        List<Dasa> mds = new ArrayList<>();
        int i = indexOf(lord);
        for (int k = 0; k < 9; k++) {
            Graha g = ORDER[(i + k) % 9];
            Dasa d = period(List.of(g), start, years(g), depth);
            mds.add(d);
            start = d.endJd();
        }
        return new Vimshottari(lord, elapsed, balance, yearDays, List.copyOf(mds));
    }

    private Dasa period(List<Graha> lords, double start, double years, int depth) {
        double end = start + years * yearDays;
        List<Dasa> sub = new ArrayList<>();
        if (lords.size() < depth) {
            int i = indexOf(lords.get(lords.size() - 1));
            double s = start;
            for (int k = 0; k < 9; k++) {
                Graha g = ORDER[(i + k) % 9];
                List<Graha> chain = new ArrayList<>(lords);
                chain.add(g);
                Dasa d = period(List.copyOf(chain), s, years * years(g) / TOTAL, depth);
                sub.add(d);
                s = d.endJd();
            }
        }
        return new Dasa(lords, start, end, years, List.copyOf(sub));
    }

    private static int indexOf(Graha g) {
        for (int i = 0; i < 9; i++) if (ORDER[i] == g) return i;
        throw new IllegalArgumentException(g.name());
    }
}
