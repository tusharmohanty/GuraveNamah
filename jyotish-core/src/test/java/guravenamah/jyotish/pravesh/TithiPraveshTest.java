package guravenamah.jyotish.pravesh;

import guravenamah.jyotish.Charts;
import guravenamah.jyotish.Parashari;
import guravenamah.jyotish.model.BirthData;
import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.Tithi;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

/** The Tithi Pravesh found in the sky (confirmed/tithi-pravesh.md), on the viewer's example birth. */
class TithiPraveshTest {
    static final Parashari P = Parashari.standard();
    static Chart birth;

    @BeforeAll
    static void init() {
        Charts.loadNative();
        birth = chart(LocalDate.of(1985, 7, 5));
    }

    static Chart chart(LocalDate d) {
        return P.charts().build(new BirthData(null, d, LocalTime.of(10, 30), "Asia/Kolkata", 28.61, 77.21, null));
    }

    static double angle(Chart c) {
        return c.position(Graha.SUN).longitude().arcTo(c.position(Graha.MOON).longitude());
    }

    @Test
    void theAngleReturnsWithTheSunInItsSign() {
        for (int year = 1; year <= 80; year++) {
            TithiPravesh p = P.tithiPravesh().pravesh(birth, year);
            YearReading y = YearReading.at(P, birth, p.at());   // the year holds the moment it begins
            assertEquals(year, y.pravesh().year());
            assertEquals(year - 1, y.previous().year());
            assertEquals(year + 1, y.next().year());
            assertEquals(p.jd(), y.chart().julianDayUt(), 1e-7);
            assertEquals(angle(birth), angle(y.chart()), 1e-3, "year " + year);
            assertEquals(birth.position(Graha.SUN).rashi(), y.chart().position(Graha.SUN).rashi());
            assertEquals(Tithi.KRISHNA_TRITIYA, y.tithi());
        }
    }

    @Test
    void theFirstYearBeginsAtBirth() {
        Instant born = Instant.parse("1985-07-05T05:00:00Z");
        TithiPravesh p = YearReading.at(P, birth, born).pravesh();
        assertEquals(0, p.year());
        assertNull(YearReading.at(P, birth, born).previous());
        assertTrue(Duration.between(born, p.at()).abs().toMillis() < 1000);
        assertThrows(IllegalArgumentException.class, () -> YearReading.at(P, birth, born.minusSeconds(60)));
    }

    /** In 2014 the Sun enters the sign hours before the angle returns, and it returns again before the Sun leaves. */
    @Test
    void ofTwoTheOneCloserToTheBirthDegree() {
        TithiPravesh p = P.tithiPravesh().pravesh(birth, 29);
        assertEquals(Choice.CLOSER, p.choice());
        assertEquals("2014-07-14", p.at().toString().substring(0, 10));
        assertEquals(1, p.others().size());
        assertEquals("2014-06-15", p.others().get(0).at().toString().substring(0, 10));
        // Until the one chosen, the year before is still running.
        assertEquals(28, YearReading.at(P, birth, Instant.parse("2014-07-01T00:00:00Z")).pravesh().year());
    }

    /** Whatever the birth sign and tithi, the years follow each other without a gap or an overlap. */
    @Test
    void yearsFollowEachOther() {
        for (int d = 0; d < 365; d += 11) {
            Chart c = chart(LocalDate.of(1970, 1, 1).plusDays(d));
            double before = P.tithiPravesh().pravesh(c, 0).jd();
            assertEquals(c.julianDayUt(), before, 1e-5);
            for (int year = 1; year <= 60; year++) {
                TithiPravesh p = P.tithiPravesh().pravesh(c, year);
                assertTrue(p.jd() - before > 320 && p.jd() - before < 420, c.birthData().date() + " year " + year);
                boolean inSign = p.chosen().sun().rashi() == c.position(Graha.SUN).rashi();
                assertEquals(p.choice() != Choice.OUTSIDE, inSign);
                assertEquals(year, P.tithiPravesh().runningAt(c, p.jd()).year());
                assertEquals(year - 1, P.tithiPravesh().runningAt(c, p.jd() - 0.01).year());
                before = p.jd();
            }
        }
    }

    /** In Svalbard the Sun does not set in July: the year has its chart, but no day or hora lord. */
    @Test
    void withoutASunrise() {
        Chart north = P.charts().build(new BirthData(null, LocalDate.of(1985, 7, 5), LocalTime.of(10, 30), "Europe/Oslo", 78.2, 15.6, null));
        YearReading y = YearReading.at(P, north, Instant.parse("2026-12-28T00:00:00Z"));
        assertNull(y.day());
        assertNull(y.ruler());
        assertNotNull(y.chart());
        assertNotNull(YearReading.at(P, birth, Instant.parse("2026-12-28T00:00:00Z")).day());
    }

    /** 2026: the third hora of a Friday is the Moon's. Cancer rises with the Moon opposite, in Capricorn. */
    @Test
    void theHoraLordRulesTheYear() {
        Ruler r = YearReading.at(P, birth, Instant.parse("2026-12-28T00:00:00Z")).ruler();
        assertEquals(Graha.MOON, r.graha());
        assertEquals(7, r.house());
        assertEquals(java.util.List.of(1, 11), r.owns());   // Cancer, and Taurus as co-lord
        assertEquals(guravenamah.jyotish.model.Rashi.CAPRICORN, r.position().rashi());
        assertNotNull(r.dignity());
    }

    @Test
    void theBirthplacesClock() {
        Instant t = Instant.parse("2014-07-14T21:43:00Z");
        assertEquals(LocalDateTime.of(2014, 7, 15, 3, 13), birth.birthData().clock(t));
        assertEquals(LocalDateTime.of(2014, 7, 15, 2, 43), new BirthData(null, null, null, "LMT", 0, 75, null).clock(t));
    }
}
