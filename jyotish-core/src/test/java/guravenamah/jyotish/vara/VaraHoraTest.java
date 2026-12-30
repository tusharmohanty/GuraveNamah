package guravenamah.jyotish.vara;

import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.Vara;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/** The day and hora of a moment, counted from sunrise (confirmed/vara-hora.md). */
class VaraHoraTest {
    /** 1 June 1984, 06:00 UT: a Friday. */
    static final double FRIDAY_SUNRISE = 2445852.75;
    static final double HOUR = 1 / 24.0, MINUTE = HOUR / 60, SECOND = MINUTE / 60;

    @Test
    void theFirstHoraIsTheDayLords() {
        VaraHora vh = VaraHora.at(FRIDAY_SUNRISE, FRIDAY_SUNRISE, FRIDAY_SUNRISE + 1, 0);
        assertEquals(LocalDate.of(1984, 6, 1), vh.date());
        assertEquals(Vara.FRIDAY, vh.vara());
        assertEquals(1, vh.hora());
        assertEquals(Graha.VENUS, vh.horaLord());
    }

    @Test
    void afterMidnightIsStillTheDayBefore() {
        // 02:30 on Saturday by the clock is the 21st hora of Friday: the Sun's.
        VaraHora vh = VaraHora.at(FRIDAY_SUNRISE + 20.5 * HOUR, FRIDAY_SUNRISE, FRIDAY_SUNRISE + 1, 0);
        assertEquals(Vara.FRIDAY, vh.vara());
        assertEquals(21, vh.hora());
        assertEquals(Graha.SUN, vh.horaLord());
    }

    @Test
    void horasAreEqualPartsOfSunriseToSunrise() {
        // A day of 24h10m has horas of 60m25s. 1h00m10s after sunrise is still the first; clock hours would make it the second.
        double next = FRIDAY_SUNRISE + 1 + 10 * MINUTE;
        assertEquals(1, VaraHora.at(FRIDAY_SUNRISE + HOUR + 10 * SECOND, FRIDAY_SUNRISE, next, 0).hora());
        assertEquals(2, VaraHora.at(FRIDAY_SUNRISE + HOUR + 30 * SECOND, FRIDAY_SUNRISE, next, 0).hora());
        // The 24th begins 23 x 60m25s = 23h09m35s after sunrise, and lasts until the next sunrise.
        assertEquals(23, VaraHora.at(FRIDAY_SUNRISE + 23 * HOUR + 9 * MINUTE, FRIDAY_SUNRISE, next, 0).hora());
        assertEquals(24, VaraHora.at(FRIDAY_SUNRISE + 23 * HOUR + 10 * MINUTE, FRIDAY_SUNRISE, next, 0).hora());
        assertEquals(24, VaraHora.at(next - SECOND, FRIDAY_SUNRISE, next, 0).hora());
    }

    @Test
    void theDateIsTheSunrisesLocalDate() {
        // A sunrise at 23:50 UT on 31 May is 05:20 on 1 June at 82.5 E, local mean time.
        double sunrise = FRIDAY_SUNRISE - 6 * HOUR - 10 * MINUTE;
        assertEquals(LocalDate.of(1984, 5, 31), VaraHora.at(sunrise, sunrise, sunrise + 1, 0).date());
        assertEquals(LocalDate.of(1984, 6, 1), VaraHora.at(sunrise, sunrise, sunrise + 1, 82.5).date());
    }

    @Test
    void onlyBetweenTheTwoSunrises() {
        assertThrows(IllegalArgumentException.class,
                () -> VaraHora.at(FRIDAY_SUNRISE - SECOND, FRIDAY_SUNRISE, FRIDAY_SUNRISE + 1, 0));
        assertThrows(IllegalArgumentException.class,
                () -> VaraHora.at(FRIDAY_SUNRISE + 1, FRIDAY_SUNRISE, FRIDAY_SUNRISE + 1, 0));
    }
}
