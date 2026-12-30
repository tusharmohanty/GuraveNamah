package guravenamah.jyotish.calc.impl;

import guravenamah.ephemeris.Ayanamsa;
import guravenamah.ephemeris.SwissEph;
import guravenamah.jyotish.calc.SolarYear;
import guravenamah.jyotish.calc.TithiPraveshCalculator;
import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.Longitude;
import guravenamah.jyotish.pravesh.TithiPravesh;
import guravenamah.jyotish.pravesh.TithiPravesh.Return;

import java.util.ArrayList;
import java.util.List;

/** The birth angle's returns from the Swiss Ephemeris, with the charts' Lahiri ayanamsa. {@link TithiPravesh} picks the year's. */
public final class SwissEphTithiPraveshCalculator implements TithiPraveshCalculator {
    /** Mean lengths in days, for first guesses only. */
    private static final double LUNAR_MONTH = 29.530589, SIDEREAL_YEAR = 365.25636;
    /** The Sun is at most 31.5 days in a sign, so two months either side hold every return in it. */
    private static final int MONTHS = 2;
    private static final int FLAGS = SwissEph.FLG_SWIEPH | SwissEph.FLG_SPEED | SwissEph.FLG_SIDEREAL;
    /** Degrees; the Moon gains this on the Sun in less than a hundredth of a second. */
    private static final double PRECISION = 1e-6;

    /** Instants are kept to the millisecond: a moment read from one still belongs to the year it began. */
    private static final double MILLISECOND = 1.0 / 86_400_000;

    private final SolarYear solarYear;

    public SwissEphTithiPraveshCalculator(SolarYear solarYear) {
        this.solarYear = solarYear;
    }

    @Override
    public TithiPravesh pravesh(Chart birth, int year) {
        if (year < 0) throw new IllegalArgumentException("a tithi pravesh is not before the birth");
        double jd = birth.julianDayUt();
        if (Double.isNaN(jd)) throw new IllegalArgumentException("a tithi pravesh needs a timed chart");
        Longitude sun = birth.position(Graha.SUN).longitude();
        double angle = sun.arcTo(birth.position(Graha.MOON).longitude());
        double sunBack = solarYear.after(jd, year);
        double guess = sunBack + Math.IEEEremainder(angle - at(sunBack)[0], 360) / 360 * LUNAR_MONTH;
        List<Return> returns = new ArrayList<>();
        for (int m = -MONTHS; m <= MONTHS; m++) returns.add(refine(guess + m * LUNAR_MONTH, angle));
        return TithiPravesh.choose(year, sun, returns);
    }

    @Override
    public TithiPravesh runningAt(Chart birth, double jd) {
        double age = jd - birth.julianDayUt();
        if (!(age >= -MILLISECOND)) throw new IllegalArgumentException("the moment is before the birth");
        // A pravesh is within a month of the Sun's return, so the running one is at most one year either side of the age.
        for (int year = (int) (age / SIDEREAL_YEAR) + 1; year > 0; year--) {
            TithiPravesh p = pravesh(birth, year);
            if (p.jd() <= jd + MILLISECOND) return p;
        }
        return pravesh(birth, 0);
    }

    private static Return refine(double t, double angle) {
        for (int i = 0; i < 20; i++) {
            double[] now = at(t);
            double gap = Math.IEEEremainder(angle - now[0], 360);
            if (Math.abs(gap) < PRECISION) return new Return(t, new Longitude(now[2]));
            t += gap / now[1];
        }
        throw new IllegalStateException("the tithi's return did not converge near JD " + t);
    }

    /** Moon minus Sun, its speed a day, and the Sun's longitude. */
    private static double[] at(double jd) {
        double[] sun = SwissEph.calcUt(jd, SwissEph.SUN, FLAGS, Ayanamsa.LAHIRI.sidMode);
        double[] moon = SwissEph.calcUt(jd, SwissEph.MOON, FLAGS, Ayanamsa.LAHIRI.sidMode);
        return new double[]{moon[0] - sun[0], moon[3] - sun[3], sun[0]};
    }
}
