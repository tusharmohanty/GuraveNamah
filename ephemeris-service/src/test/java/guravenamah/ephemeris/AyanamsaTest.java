package guravenamah.ephemeris;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Lahiri ayanamsa against the official definition and Indian Astronomical Ephemeris (IAE) tables. */
class AyanamsaTest {
    @BeforeAll
    static void init() {
        Native.init();
    }

    private static double arcsec(int d, int m, double s) {
        return d * 3600 + m * 60 + s;
    }

    @Test
    void calendarReformCommitteeDefinition() {
        // ICRC (1955): 23°15'00" on 21 March 1956, 0h Ephemeris Time; revised to 23°15'00.658" in IAE 1985+.
        double jd = SwissEph.julianDay(1956, 3, 21, 0) - 31.6 / 86400.0;   // ET - UT was about 31.6 s
        assertEquals(arcsec(23, 15, 0.658), SwissEph.ayanamsaUt(jd, SwissEph.FLG_SWIEPH, Ayanamsa.LAHIRI.sidMode) * 3600, 1.0);
        assertEquals(arcsec(23, 15, 0.0), SwissEph.ayanamsaUt(jd, SwissEph.FLG_SWIEPH, Ayanamsa.LAHIRI_ICRC.sidMode) * 3600, 1.0);
    }

    @Test
    void indianAstronomicalEphemeris2019TrueAyanamsa() {
        // IAE 2019 p. 427 true ayanamsa, 0h UT (as transcribed in the Swiss Ephemeris docs, Appendix E).
        double[][] rows = {{2019, 1, 1, 24, 7, 6.0}, {2019, 1, 16, 24, 7, 8.4}, {2019, 1, 31, 24, 7, 10.9}};
        for (double[] r : rows) {
            double jd = SwissEph.julianDay((int) r[0], (int) r[1], (int) r[2], 0);
            double got = SwissEph.ayanamsaUt(jd, SwissEph.FLG_SWIEPH, Ayanamsa.LAHIRI.sidMode) * 3600;
            assertEquals(arcsec((int) r[3], (int) r[4], r[5]), got, 0.5, "IAE " + (int) r[0] + "-" + (int) r[1] + "-" + (int) r[2]);
        }
    }
}
