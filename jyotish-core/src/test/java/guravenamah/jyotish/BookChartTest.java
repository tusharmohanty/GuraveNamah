package guravenamah.jyotish;

import guravenamah.jyotish.model.BirthData;
import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Dignity;
import guravenamah.jyotish.model.Rashi;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;

import static guravenamah.jyotish.model.Graha.*;
import static org.junit.jupiter.api.Assertions.*;

/** End to end through the Swiss Ephemeris: the Pindayu example, Santhanam Vol 1 pp. 419-420. */
class BookChartTest {
    @BeforeAll
    static void init() {
        Charts.loadNative();
    }

    @Test
    void pindayuExample1944() {
        Parashari p = Parashari.standard();
        Chart c = p.charts().build(new BirthData("Pindayu example", LocalDate.of(1944, 5, 21), LocalTime.of(19, 1, 15),
                "Asia/Kolkata", 13 + 40 / 60.0, 79 + 20 / 60.0, "13N40 79E20"));
        assertEquals(Rashi.SCORPIO, c.lagnaRashi());
        // Book: Sun Taurus, Moon/Mercury/Venus Aries, Mars/Jupiter/Rahu Cancer, Saturn Gemini, Ketu Capricorn.
        assertEquals(7, c.houseOf(SUN));
        assertEquals(6, c.houseOf(MOON));
        assertEquals(9, c.houseOf(JUPITER));
        assertEquals(9, c.houseOf(MARS));
        assertEquals(8, c.houseOf(SATURN));
        assertEquals(3, c.houseOf(KETU));
        assertTrue(c.position(RAHU).retrograde());

        assertEquals(Dignity.EXALTED, p.dignity().dignity(c, JUPITER));     // Jupiter in Cancer
        assertEquals(Dignity.DEBILITATED, p.dignity().dignity(c, MARS));    // Mars in Cancer
        // Jupiter in the 9th fully aspects the 1st (its 5th), 3rd (7th) and 5th (9th).
        var houses = p.aspects().aspectsCastBy(c, JUPITER).stream().filter(a -> a.isFull()).map(a -> a.house()).toList();
        assertEquals(java.util.List.of(1, 3, 5), houses);
    }
}
