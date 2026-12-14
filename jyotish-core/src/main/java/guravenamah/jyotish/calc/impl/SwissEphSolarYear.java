package guravenamah.jyotish.calc.impl;

import guravenamah.ephemeris.Ayanamsa;
import guravenamah.ephemeris.SwissEph;
import guravenamah.jyotish.calc.SolarYear;

/**
 * The Sun's motion from the Swiss Ephemeris, with the charts' Lahiri ayanamsa. A life's dashas can begin before 1800 or end
 * after 2399, where the data files stop; there the library's built-in model answers, which for the Sun is as good.
 */
public final class SwissEphSolarYear implements SolarYear {
    /** Mean length in days, for the first guess only. */
    private static final double SIDEREAL_YEAR = 365.25636;
    private static final int FLAGS = SwissEph.FLG_SWIEPH | SwissEph.FLG_SPEED | SwissEph.FLG_SIDEREAL;
    /** Degrees; the Sun covers this in a hundredth of a second. */
    private static final double PRECISION = 1e-7;

    @Override
    public double after(double jd, double years) {
        if (years == 0) return jd;
        double target = sun(jd)[0] + 360 * (years - Math.floor(years));
        double t = jd + years * SIDEREAL_YEAR;   // at most about 4 days out, so the nearest pass is the right one
        for (int i = 0; i < 10; i++) {
            double[] s = sun(t);
            double gap = Math.IEEEremainder(target - s[0], 360);
            t += gap / s[3];
            if (Math.abs(gap) < PRECISION) return t;
        }
        throw new IllegalStateException("the Sun's return did not converge near JD " + t);
    }

    private static double[] sun(double jd) {
        return SwissEph.calcUt(jd, SwissEph.SUN, FLAGS, Ayanamsa.LAHIRI.sidMode);
    }
}
