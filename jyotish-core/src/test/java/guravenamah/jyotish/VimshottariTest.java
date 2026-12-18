package guravenamah.jyotish;

import guravenamah.ephemeris.Ayanamsa;
import guravenamah.ephemeris.SwissEph;
import guravenamah.jyotish.calc.impl.ParashariVimshottariCalculator;
import guravenamah.jyotish.calc.impl.SwissEphSolarYear;
import guravenamah.jyotish.model.BirthData;
import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Dasa;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.Nakshatra;
import guravenamah.jyotish.model.Vimshottari;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.List;

import static guravenamah.jyotish.model.Graha.*;
import static org.junit.jupiter.api.Assertions.*;

class VimshottariTest {
    static final Parashari P = Parashari.standard();
    static Chart chart;

    @BeforeAll
    static void init() {
        Charts.loadNative();
        chart = P.charts().build(new BirthData("Pindayu example", LocalDate.of(1944, 5, 21), LocalTime.of(19, 1, 15),
                "Asia/Kolkata", 13 + 40 / 60.0, 79 + 20 / 60.0, "13N40 79E20"));
    }

    @Test
    void birthLordAndBalance() {
        Vimshottari v = P.vimshottari().vimshottari(chart, 1);
        Nakshatra n = chart.position(MOON).longitude().nakshatra();
        assertEquals(n.lord(), v.birthLord());
        double elapsed = (chart.position(MOON).longitude().degrees() - n.start()) / Nakshatra.SPAN;
        assertEquals(ParashariVimshottariCalculator.years(n.lord()) * (1 - elapsed), v.balanceYears(), 1e-9);
        // The first mahadasha ends exactly the balance after birth, in the Sun's years.
        Dasa first = v.mahadashas().get(0);
        assertEquals(new SwissEphSolarYear().after(chart.julianDayUt(), v.balanceYears()), first.endJd(), 1e-6);
        assertTrue(first.startJd() <= chart.julianDayUt());
        assertEquals(List.of(first), v.runningAt(chart.julianDayUt()));
    }

    @Test
    void sequenceAndTotals() {
        Vimshottari v = P.vimshottari().vimshottari(chart, 3);
        assertEquals(9, v.mahadashas().size());
        double total = 0;
        for (int i = 0; i < 9; i++) {
            Dasa md = v.mahadashas().get(i);
            total += md.years();
            if (i > 0) assertEquals(v.mahadashas().get(i - 1).endJd(), md.startJd(), 1e-9);
            // Antardashas start with the mahadasha lord and fill it exactly.
            assertEquals(md.lord(), md.sub().get(0).lord());
            assertEquals(md.startJd(), md.sub().get(0).startJd(), 1e-9);
            assertEquals(md.endJd(), md.sub().get(8).endJd(), 1e-6);
            assertEquals(md.years(), md.sub().stream().mapToDouble(Dasa::years).sum(), 1e-9);
            for (Dasa ad : md.sub()) {
                assertEquals(9, ad.sub().size());
                assertEquals(ad.endJd(), ad.sub().get(8).endJd(), 1e-6);
                assertTrue(ad.sub().get(0).sub().isEmpty());
            }
        }
        assertEquals(120, total, 1e-9);
        // Order after Ketu: Venus, Sun, Moon, Mars, Rahu, Jupiter, Saturn, Mercury.
        List<Graha> order = v.mahadashas().stream().map(Dasa::lord).toList();
        List<Graha> cycle = List.of(KETU, VENUS, SUN, MOON, MARS, RAHU, JUPITER, SATURN, MERCURY);
        int start = cycle.indexOf(order.get(0));
        for (int i = 0; i < 9; i++) assertEquals(cycle.get((start + i) % 9), order.get(i));
    }

    /** Every period is as long as the Sun needs for its years: the Sun's place at a boundary gives the years back. */
    @Test
    void theSunMeasuresEveryPeriod() {
        Vimshottari v = P.vimshottari().vimshottari(chart, 3);
        double previous = v.mahadashas().get(0).startJd();
        for (Dasa md : v.mahadashas()) {
            for (Dasa ad : md.sub()) {
                for (Dasa pd : ad.sub()) {
                    assertEquals(previous, pd.startJd(), 0, "no gap before " + pd.lords());
                    assertEquals(0, Math.IEEEremainder(sun(pd.endJd()) - sun(pd.startJd()) - 360 * pd.years(), 360), 1e-5, pd.lords().toString());
                    assertEquals(pd.years() * 365.256, pd.endJd() - pd.startJd(), 4, pd.lords().toString());
                    previous = pd.endJd();
                }
            }
        }
        assertEquals(120 * 365.25636, previous - v.mahadashas().get(0).startJd(), 0.1);
    }

    /** Nine-year periods of Mahatma Gandhi's Shula dasha as Rath prints them, Brihat Nakshatra p. 68, in +04:38. */
    @ParameterizedTest
    @CsvSource({"9, 1878-10-02T14:41:40", "18, 1887-10-02T22:10:13", "27, 1896-10-02T05:32:43", "36, 1905-10-03T12:49:26",
            "45, 1914-10-03T20:11:30", "54, 1923-10-04T03:42:20", "63, 1932-10-03T10:55:15", "72, 1941-10-03T18:19:54",
            "81, 1950-10-04T01:41:22", "90, 1959-10-04T09:03:30", "99, 1968-10-03T16:25:46", "108, 1977-10-03T23:44:03"})
    void printedDates(int years, LocalDateTime printed) {
        double birth = julianDay(LocalDateTime.parse("1869-10-02T07:31:00"));
        double minutes = (new SwissEphSolarYear().after(birth, years) - julianDay(printed)) * 24 * 60;
        assertEquals(0, minutes, 1, "minutes off the printed time");
    }

    /** Dashas that begin before 1800 or end after 2399, outside the ephemeris files, still run on without a break. */
    @ParameterizedTest
    @CsvSource({"1801-01-05", "2395-06-01"})
    void lifeBeyondTheEphemerisFiles(LocalDate date) {
        Chart c = P.charts().build(new BirthData("edge", date, LocalTime.NOON, "Z", 51.5, 0, "London"));
        List<Dasa> mds = P.vimshottari().vimshottari(c, 1).mahadashas();
        assertEquals(120 * 365.25636, mds.get(8).endJd() - mds.get(0).startJd(), 0.1);
        for (Dasa md : mds) assertEquals(md.years() * 365.25636, md.endJd() - md.startJd(), 0.1, md.lord().name());
    }

    private static double sun(double jd) {
        return SwissEph.calcUt(jd, SwissEph.SUN, SwissEph.FLG_SWIEPH | SwissEph.FLG_SIDEREAL, Ayanamsa.LAHIRI.sidMode)[0];
    }

    /** A clock time in +04:38 as a Julian day (UT). */
    private static double julianDay(LocalDateTime t) {
        return 2440587.5 + t.toEpochSecond(ZoneOffset.ofHoursMinutes(4, 38)) / 86400.0;
    }

    @Test
    void antardashaLength() {
        // Venus-Sun bhukti: 20 x 6 / 120 = 1 year. Sun-Sun: 6 x 6 / 120 = 0.3 years.
        Vimshottari v = P.vimshottari().vimshottari(chart, 2);
        for (Dasa md : v.mahadashas()) {
            for (Dasa ad : md.sub()) {
                double expected = ParashariVimshottariCalculator.years(md.lord())
                        * ParashariVimshottariCalculator.years(ad.lord()) / 120;
                assertEquals(expected, ad.years(), 1e-12);
                assertEquals(List.of(md.lord(), ad.lord()), ad.lords());
            }
        }
    }
}
