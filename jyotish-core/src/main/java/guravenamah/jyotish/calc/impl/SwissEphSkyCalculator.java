package guravenamah.jyotish.calc.impl;

import guravenamah.ephemeris.SwissEph;
import guravenamah.jyotish.calc.SkyCalculator;
import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.Sky;

import java.util.EnumMap;
import java.util.Map;

/**
 * Sky facts from the Swiss Ephemeris. Sunrise is the upper limb with refraction (almanac sunrise);
 * the Vedic day is sunrise to next sunrise, so a birth before sunrise belongs to the previous day.
 * Mean longitudes for chesta bala use Meeus, Astronomical Algorithms, table 31.A (mean equinox of date).
 */
public final class SwissEphSkyCalculator implements SkyCalculator {
    private static final int EQUATORIAL = 2048;
    private static final int CALC_MTRANSIT = 4;

    @Override
    public Sky sky(Chart chart) {
        double jd = chart.julianDayUt();
        if (Double.isNaN(jd) || chart.birthData() == null) {
            throw new IllegalArgumentException("sky facts need a timed chart built from birth data");
        }
        double lat = chart.birthData().latitude(), lon = chart.birthData().longitude();

        double rise = SwissEph.riseTrans(jd - 1.5, SwissEph.SUN, SwissEph.CALC_RISE, lon, lat, 0);
        double next = SwissEph.riseTrans(rise + 0.01, SwissEph.SUN, SwissEph.CALC_RISE, lon, lat, 0);
        while (next <= jd) {
            rise = next;
            next = SwissEph.riseTrans(rise + 0.01, SwissEph.SUN, SwissEph.CALC_RISE, lon, lat, 0);
        }
        double set = SwissEph.riseTrans(rise + 0.01, SwissEph.SUN, SwissEph.CALC_SET, lon, lat, 0);
        double noon = SwissEph.riseTrans(jd - 0.5, SwissEph.SUN, CALC_MTRANSIT, lon, lat, 0);

        Map<Graha, Double> decl = new EnumMap<>(Graha.class);
        Map<Graha, Double> trop = new EnumMap<>(Graha.class);
        for (Graha g : Graha.SEVEN) {
            int ipl = id(g);
            decl.put(g, SwissEph.calcUt(jd, ipl, SwissEph.FLG_SWIEPH | EQUATORIAL, 1)[1]);
            trop.put(g, SwissEph.calcUt(jd, ipl, SwissEph.FLG_SWIEPH, 1)[0]);
        }
        return new Sky(jd, rise, set, next, noon, decl, meanLongitudes(jd), trop);
    }

    static Map<Graha, Double> meanLongitudes(double jd) {
        double t = (jd - 2451545.0) / 36525.0;
        Map<Graha, Double> m = new EnumMap<>(Graha.class);
        m.put(Graha.SUN, norm(280.46646 + 36000.76983 * t));
        m.put(Graha.MERCURY, norm(252.250906 + 149474.0722491 * t));
        m.put(Graha.VENUS, norm(181.979801 + 58519.2130302 * t));
        m.put(Graha.MARS, norm(355.433000 + 19141.6964471 * t));
        m.put(Graha.JUPITER, norm(34.351519 + 3036.3027748 * t));
        m.put(Graha.SATURN, norm(50.077444 + 1223.5110686 * t));
        return m;
    }

    private static double norm(double d) {
        d %= 360;
        return d < 0 ? d + 360 : d;
    }

    private static int id(Graha g) {
        return switch (g) {
            case SUN -> SwissEph.SUN; case MOON -> SwissEph.MOON; case MARS -> SwissEph.MARS;
            case MERCURY -> SwissEph.MERCURY; case JUPITER -> SwissEph.JUPITER; case VENUS -> SwissEph.VENUS;
            case SATURN -> SwissEph.SATURN; default -> throw new IllegalArgumentException(g.name());
        };
    }
}
