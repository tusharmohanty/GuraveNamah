package guravenamah.jyotish.calc.impl;

import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.Vara;
import guravenamah.jyotish.rules.ShadbalaRules;
import guravenamah.jyotish.rules.SphutaDrishtiRules;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.temporal.JulianFields;

import static guravenamah.jyotish.calc.impl.ParashariShadbalaCalculator.*;
import static guravenamah.jyotish.model.Graha.*;
import static org.junit.jupiter.api.Assertions.*;

/** Pure-arithmetic parts of shadbala, checked against Santhanam's worked figures (Vol 1, ch. 27). */
class ShadbalaRulesTest {

    @Test
    void ucchaSanthanamExample() {
        // Sun in Pisces 12°15', debilitation point Libra 10°: 152°15' / 3. The book prints 50.25; the arithmetic is 50.75.
        assertEquals(50.75, uccha(342.25, 190), 1e-9);
        assertEquals(60, uccha(10, 190), 1e-9);     // at the exaltation point
        assertEquals(0, uccha(190, 190), 1e-9);
    }

    @Test
    void ahargana1June1984() {
        // Santhanam: A = 65295; the year began on a Thursday, the month on a Friday, and the day is a Friday.
        long a = 65295;
        assertEquals(JUPITER, abdaLord(a));
        assertEquals(VENUS, masaLord(a));
        assertEquals(VENUS, weekdayLord(a));
        // The same anchor through the Julian day number: 1 June 1984 = JDN 2445853, and Vara agrees it is a Friday.
        assertEquals(65295, 2445853L - AHARGANA_EPOCH);
        assertEquals(Vara.FRIDAY, Vara.of(LocalDate.EPOCH.with(JulianFields.JULIAN_DAY, 2445853L)));
    }

    @Test
    void santhanamsWeekdayIndexAgreesWithVara() {
        // His index counts 1 = Sunday; across a fortnight it gives the lord Vara gives for the same date.
        for (long a = 65290; a < 65304; a++) {
            Vara day = Vara.of(LocalDate.EPOCH.with(JulianFields.JULIAN_DAY, a + AHARGANA_EPOCH));
            assertEquals(day.lord(), weekdayLord(a), "A = " + a);
        }
    }

    @Test
    void ayanaBala() {
        // No declination: 23°27' x 1.2793 = 30 for everyone, doubled for the Sun.
        assertEquals(30.0, ayana(MARS, 0), 0.01);
        assertEquals(60.0, ayana(SUN, 0), 0.02);
        // Sun at the northern solstice: (23.45 + 23.45) x 1.2793 = 60, doubled 120.
        assertEquals(120.0, ayana(SUN, 23.45), 0.05);
        assertEquals(0.0, ayana(MOON, 23.45), 1e-9);   // the Moon gains in the south
        assertEquals(60.0, ayana(MERCURY, -23.45), 0.05); // Mercury always adds
    }

    @Test
    void chestaKendra() {
        // Outer planet at opposition (retrograde): mean ≈ true ≈ Sun + 180 → kendra 180 → 60 virupas.
        assertEquals(180, ParashariShadbalaCalculator.chestaKendra(100, 280, 280), 1e-9);
        // At conjunction with the Sun: kendra 0.
        assertEquals(0, ParashariShadbalaCalculator.chestaKendra(100, 100, 100), 1e-9);
        // Wrap across 0°: mean 350, true 10 average 0, seeghrocca 180 → 180.
        assertEquals(180, ParashariShadbalaCalculator.chestaKendra(180, 350, 10), 1e-9);
    }

    @Test
    void sphutaDrishti() {
        assertEquals(60, SphutaDrishtiRules.virupas(SUN, 180), 1e-9);      // full 7th
        assertEquals(0, SphutaDrishtiRules.virupas(SUN, 20), 1e-9);
        assertEquals(45, SphutaDrishtiRules.virupas(SUN, 90), 1e-9);       // 4th: 3/4
        assertEquals(60, SphutaDrishtiRules.virupas(MARS, 90), 1e-9);      // Mars adds 15 on the 4th
        assertEquals(60, SphutaDrishtiRules.virupas(JUPITER, 120), 1e-9);  // Jupiter adds 30 on the 5th
        assertEquals(60, SphutaDrishtiRules.virupas(SATURN, 60), 1e-9);    // Saturn adds 45 on the 3rd
        assertEquals(60, SphutaDrishtiRules.virupas(SATURN, 80), 1e-9);    // capped
    }

    @Test
    void naisargikaAndMinimums() {
        assertEquals(60, ShadbalaRules.naisargika(SUN), 1e-9);
        assertEquals(60.0 / 7, ShadbalaRules.naisargika(SATURN), 1e-9);
        double sum = 0;
        for (Graha g : Graha.SEVEN) sum += ShadbalaRules.requiredRupas(g);
        assertEquals(41.5, sum, 1e-9);   // 390+360+300+420+390+330+300 virupas
    }
}
