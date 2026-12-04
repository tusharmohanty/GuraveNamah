package guravenamah.jyotish;

import guravenamah.jyotish.calc.impl.ParashariVargaCalculator;
import guravenamah.jyotish.model.Longitude;
import guravenamah.jyotish.model.Rashi;
import guravenamah.jyotish.model.Varga;
import org.junit.jupiter.api.Test;

import static guravenamah.jyotish.model.Rashi.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

/** Start rules of BPHS ch. 6 (rulebook "Divisional charts"). */
class VargaTest {
    private static Rashi v(Rashi r, double deg, Varga varga) {
        return ParashariVargaCalculator.sign(Longitude.of(r, deg), varga);
    }

    @Test
    void hora() {
        assertEquals(LEO, v(ARIES, 10, Varga.D2));     // odd sign, 1st half: Sun
        assertEquals(CANCER, v(ARIES, 20, Varga.D2));
        assertEquals(CANCER, v(TAURUS, 10, Varga.D2)); // even sign, 1st half: Moon
        assertEquals(LEO, v(TAURUS, 20, Varga.D2));
    }

    @Test
    void drekkanaAndChaturthamsa() {
        assertEquals(ARIES, v(ARIES, 5, Varga.D3));
        assertEquals(LEO, v(ARIES, 15, Varga.D3));         // 5th from Aries
        assertEquals(SAGITTARIUS, v(ARIES, 25, Varga.D3)); // 9th
        assertEquals(LIBRA, v(ARIES, 20, Varga.D4));       // 3rd part -> 7th from Aries
        assertEquals(AQUARIUS, v(TAURUS, 25, Varga.D4));   // 4th part -> 10th from Taurus
    }

    @Test
    void saptamsaDasamsaDwadasamsa() {
        assertEquals(ARIES, v(ARIES, 1, Varga.D7));
        assertEquals(SCORPIO, v(TAURUS, 1, Varga.D7));     // even: from the 7th
        assertEquals(CAPRICORN, v(TAURUS, 1, Varga.D10));  // even: from the 9th
        assertEquals(CAPRICORN, v(ARIES, 28, Varga.D10));  // odd: 10th part from Aries
        assertEquals(PISCES, v(ARIES, 29, Varga.D12));     // 12th part
    }

    @Test
    void navamsa() {
        assertEquals(ARIES, v(ARIES, 1, Varga.D9));        // movable: from itself
        assertEquals(CAPRICORN, v(TAURUS, 1, Varga.D9));   // fixed: from the 9th
        assertEquals(LIBRA, v(GEMINI, 1, Varga.D9));       // dual: from the 5th
        assertEquals(PISCES, v(PISCES, 29, Varga.D9));     // last navamsa of the zodiac
    }

    @Test
    void higherVargas() {
        assertEquals(ARIES, v(CANCER, 1, Varga.D16));      // movable: Aries
        assertEquals(LEO, v(LEO, 1, Varga.D16));           // fixed: Leo
        assertEquals(SAGITTARIUS, v(LEO, 1, Varga.D20));   // fixed: Sagittarius
        assertEquals(LEO, v(GEMINI, 1, Varga.D20));        // dual: Leo
        assertEquals(CANCER, v(TAURUS, 1, Varga.D24));     // even: Cancer
        assertEquals(CAPRICORN, v(SCORPIO, 1, Varga.D27)); // water: Capricorn
        assertEquals(LIBRA, v(TAURUS, 0.5, Varga.D40));    // even: Libra (parts are 45')
        assertEquals(SAGITTARIUS, v(PISCES, 0.5, Varga.D45)); // dual: Sagittarius (parts are 40')
    }

    @Test
    void trimsamsa() {
        assertEquals(ARIES, v(ARIES, 3, Varga.D30));
        assertEquals(AQUARIUS, v(ARIES, 7, Varga.D30));
        assertEquals(SAGITTARIUS, v(LEO, 17, Varga.D30));
        assertEquals(GEMINI, v(LEO, 24, Varga.D30));
        assertEquals(LIBRA, v(LEO, 27, Varga.D30));
        assertEquals(TAURUS, v(TAURUS, 3, Varga.D30));
        assertEquals(VIRGO, v(TAURUS, 11, Varga.D30));
        assertEquals(PISCES, v(TAURUS, 15, Varga.D30));
        assertEquals(CAPRICORN, v(TAURUS, 22, Varga.D30));
        assertEquals(SCORPIO, v(TAURUS, 28, Varga.D30));
    }

    @Test
    void shashtiamsaSanthanamExample() {
        // Santhanam ch. 6: Venus at Capricorn 13°25' -> Pisces.
        assertEquals(PISCES, ParashariVargaCalculator.sign(Longitude.of(CAPRICORN, 13, 25, 0), Varga.D60));
    }
}
