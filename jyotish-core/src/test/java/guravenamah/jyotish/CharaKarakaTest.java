package guravenamah.jyotish;

import guravenamah.jyotish.model.CharaKarakas;
import guravenamah.jyotish.model.CharaKarakas.Role;
import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Rashi;
import org.junit.jupiter.api.Test;

import java.util.List;

import static guravenamah.jyotish.model.Graha.*;
import static org.junit.jupiter.api.Assertions.*;

class CharaKarakaTest {
    private final Parashari p = Parashari.standard();

    static double dms(int d, int m, int s) {
        return d + m / 60.0 + s / 3600.0;
    }

    @Test
    void santhanamStandardNativity() {
        // Santhanam Vol 1, notes to ch. 32 vv. 13-17 (standard nativity of ch. 29), eight karakas:
        // Moon 27°35'46", Venus 27°17'50", Jupiter 26°07'13", Rahu 22°22'54" (reversed), Mercury 14°54'13",
        // Sun 7°12'18", Mars 6°18'46", Saturn 3°09'41". Signs do not matter for the ranking.
        Chart c = Charts.lagna(Rashi.ARIES, 1)
                .put(MOON, Rashi.ARIES, dms(27, 35, 46))
                .put(VENUS, Rashi.LEO, dms(27, 17, 50))
                .put(JUPITER, Rashi.TAURUS, dms(26, 7, 13))
                .put(RAHU, Rashi.GEMINI, 30 - dms(22, 22, 54), -0.05)
                .put(KETU, Rashi.SAGITTARIUS, 30 - dms(22, 22, 54), -0.05)
                .put(MERCURY, Rashi.LEO, dms(14, 54, 13))
                .put(SUN, Rashi.LEO, dms(7, 12, 18))
                .put(MARS, Rashi.CANCER, dms(6, 18, 46))
                .put(SATURN, Rashi.VIRGO, dms(3, 9, 41))
                .chart();
        CharaKarakas ck = p.charaKarakas().charaKarakas(c);
        assertEquals(List.of(MOON, VENUS, JUPITER, RAHU, MERCURY, SUN, MARS, SATURN), ck.ranking());
        assertEquals(MOON, ck.atmakaraka());
        assertEquals(VENUS, ck.of(Role.AMATYA));
        assertEquals(JUPITER, ck.of(Role.BHRATRU));
        assertEquals(RAHU, ck.of(Role.MATRU));
        assertEquals(MERCURY, ck.of(Role.PITRU));
        assertEquals(SUN, ck.of(Role.PUTRA));
        assertEquals(MARS, ck.of(Role.GNATI));
        assertEquals(SATURN, ck.of(Role.DARA));
        assertFalse(ck.matruPutraMerged());
        assertTrue(ck.fixedFallback().isEmpty());
        // Moon at Aries 27°35' is in the 9th navamsa of Aries: Sagittarius.
        assertEquals(Rashi.SAGITTARIUS, ck.karakamsa());
    }

    @Test
    void tieMergesMatruAndPutra() {
        // Mars and Venus tie at 20°00'00": they share Bhratru, Matru = Putra, and Dara is still filled.
        Chart c = Charts.lagna(Rashi.ARIES, 1)
                .put(SUN, Rashi.ARIES, 29).put(MOON, Rashi.TAURUS, 25)
                .put(MARS, Rashi.GEMINI, 20).put(VENUS, Rashi.CANCER, 20)
                .put(MERCURY, Rashi.LEO, 15).put(JUPITER, Rashi.VIRGO, 10).put(SATURN, Rashi.LIBRA, 5)
                .put(RAHU, Rashi.SCORPIO, 28, -0.05).put(KETU, Rashi.TAURUS, 28, -0.05)   // Rahu 2° effective
                .chart();
        CharaKarakas ck = p.charaKarakas().charaKarakas(c);
        assertTrue(ck.matruPutraMerged());
        assertEquals(SUN, ck.atmakaraka());
        assertEquals(MOON, ck.of(Role.AMATYA));
        assertEquals(List.of(MARS, VENUS), ck.karakas().get(Role.BHRATRU));
        assertNull(ck.of(Role.BHRATRU));
        assertEquals(MERCURY, ck.of(Role.MATRU));
        assertEquals(MERCURY, ck.of(Role.PUTRA));
        assertEquals(JUPITER, ck.of(Role.PITRU));
        assertEquals(SATURN, ck.of(Role.GNATI));
        assertEquals(RAHU, ck.of(Role.DARA));
        assertTrue(ck.fixedFallback().isEmpty());
    }

    @Test
    void twoTiesLeaveDaraToVenus() {
        // Two separate ties: seven slots, six groups, so Dara is vacant and falls back to Venus.
        Chart c = Charts.lagna(Rashi.ARIES, 1)
                .put(SUN, Rashi.ARIES, 29).put(MOON, Rashi.TAURUS, 29)
                .put(MARS, Rashi.GEMINI, 20).put(VENUS, Rashi.CANCER, 20)
                .put(MERCURY, Rashi.LEO, 15).put(JUPITER, Rashi.VIRGO, 10).put(SATURN, Rashi.LIBRA, 5)
                .put(RAHU, Rashi.SCORPIO, 28, -0.05).put(KETU, Rashi.TAURUS, 28, -0.05)
                .chart();
        CharaKarakas ck = p.charaKarakas().charaKarakas(c);
        assertTrue(ck.karakas().get(Role.DARA).isEmpty());
        assertEquals(List.of(VENUS), ck.fixedFallback().get(Role.DARA));
        assertEquals(List.of(SUN, MOON), ck.karakas().get(Role.ATMA));
        assertEquals(SUN, ck.atmakaraka());   // first listed reads as AK
    }
}
