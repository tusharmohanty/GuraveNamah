package guravenamah.jyotish.calc.impl;

import guravenamah.jyotish.calc.SolarYear;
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
 * The years are the Sun's, counted from birth ({@link SolarYear}).
 */
public final class ParashariVimshottariCalculator implements VimshottariCalculator {
    /** The order of the nakshatra lords, from Ketu (ch. 46 v. 15). */
    private static final List<Graha> ORDER = Nakshatra.lordsInOrder();
    public static final double TOTAL = 120;

    private final SolarYear year;

    public ParashariVimshottariCalculator(SolarYear year) {
        this.year = year;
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
        double from = -lordYears * elapsed;   // years from birth: the first dasha began before it
        double start = year.after(jd, from);

        List<Dasa> mds = new ArrayList<>();
        int i = ORDER.indexOf(lord);
        for (int k = 0; k < 9; k++) {
            Graha g = ORDER.get((i + k) % 9);
            double end = year.after(jd, from + years(g));
            mds.add(period(jd, List.of(g), from, years(g), start, end, depth));
            from += years(g);
            start = end;
        }
        return new Vimshottari(lord, elapsed, balance, List.copyOf(mds));
    }

    /**
     * A period and its sub-periods.
     *
     * @param birth  Julian day of birth, from which years are counted
     * @param from   years from birth to the period's start
     * @param start  the same moment as a Julian day; {@code end} is {@code from + years}
     */
    private Dasa period(double birth, List<Graha> lords, double from, double years, double start, double end, int depth) {
        List<Dasa> sub = new ArrayList<>();
        if (lords.size() < depth) {
            int i = ORDER.indexOf(lords.get(lords.size() - 1));
            double f = from, s = start;
            for (int k = 0; k < 9; k++) {
                Graha g = ORDER.get((i + k) % 9);
                List<Graha> chain = new ArrayList<>(lords);
                chain.add(g);
                double y = years * years(g) / TOTAL;
                double e = k == 8 ? end : year.after(birth, f + y);   // the last one ends with the whole period
                sub.add(period(birth, List.copyOf(chain), f, y, s, e, depth));
                f += y;
                s = e;
            }
        }
        return new Dasa(lords, start, end, years, List.copyOf(sub));
    }
}
