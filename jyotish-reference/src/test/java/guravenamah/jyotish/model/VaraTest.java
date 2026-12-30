package guravenamah.jyotish.model;

import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static guravenamah.jyotish.model.Graha.*;
import static org.junit.jupiter.api.Assertions.*;

/** The weekdays and their horas, as Rath gives them in "Graha Names and Order" (confirmed/vara-hora.md). */
class VaraTest {

    @Test
    void sundaysHorasAreTheSlides() {
        // His slide "Hora and Vara (Weekdays) Order", the Sunday column.
        List<Graha> slide = List.of(SUN, VENUS, MERCURY, MOON, SATURN, JUPITER, MARS, SUN, VENUS, MERCURY, MOON, SATURN,
                JUPITER, MARS, SUN, VENUS, MERCURY, MOON, SATURN, JUPITER, MARS, SUN, VENUS, MERCURY);
        List<Graha> ours = new ArrayList<>();
        for (int n = 1; n <= Vara.HORAS; n++) ours.add(Vara.SUNDAY.horaLord(n));
        assertEquals(slide, ours);
    }

    @Test
    void fridaysHoras() {
        // The 1st, 8th and 15th are Venus's, then Mercury, the Moon and Saturn; the 24th is the Moon's.
        assertEquals(VENUS, Vara.FRIDAY.horaLord(1));
        assertEquals(VENUS, Vara.FRIDAY.horaLord(8));
        assertEquals(VENUS, Vara.FRIDAY.horaLord(15));
        assertEquals(MERCURY, Vara.FRIDAY.horaLord(16));
        assertEquals(MOON, Vara.FRIDAY.horaLord(17));
        assertEquals(SATURN, Vara.FRIDAY.horaLord(18));
        assertEquals(MOON, Vara.FRIDAY.horaLord(24));
    }

    @Test
    void theNextDayBelongsToTheLordOfThe25thHora() {
        for (Vara v : Vara.values()) {
            int last = BY_SPEED.indexOf(v.horaLord(Vara.HORAS));
            assertEquals(BY_SPEED.get((last + 1) % 7), v.next().lord(), v.name());
            // The same graha is the 4th from the day lord in the speed order.
            assertEquals(BY_SPEED.get((BY_SPEED.indexOf(v.lord()) + 3) % 7), v.next().lord(), v.name());
        }
    }

    @Test
    void theSunHasTheFirstDayAndTheNodesNone() {
        assertEquals(SUN, Vara.values()[0].lord());
        for (Vara v : Vara.values()) {
            assertFalse(v.lord().isNode());
            for (int n = 1; n <= Vara.HORAS; n++) assertFalse(v.horaLord(n).isNode());
        }
    }

    @Test
    void onlyTwentyFourHoras() {
        assertThrows(IllegalArgumentException.class, () -> Vara.MONDAY.horaLord(0));
        assertThrows(IllegalArgumentException.class, () -> Vara.MONDAY.horaLord(25));
    }

    @Test
    void calendar() {
        assertEquals(Vara.FRIDAY, Vara.of(LocalDate.of(1984, 6, 1)));     // Santhanam's ahargana anchor
        assertEquals(Vara.FRIDAY, Vara.of(LocalDate.of(1984, 2, 17)));    // his Adhana example
        for (Vara v : Vara.values()) assertEquals(v, Vara.of(v.dayOfWeek()));
        assertEquals(Vara.SUNDAY, Vara.of(DayOfWeek.SUNDAY));
        assertEquals("Shukravara", Vara.FRIDAY.sanskrit());
        assertEquals("Friday", Vara.FRIDAY.displayName());
    }
}
