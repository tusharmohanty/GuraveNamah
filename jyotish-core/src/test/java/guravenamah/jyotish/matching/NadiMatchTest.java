package guravenamah.jyotish.matching;

import guravenamah.jyotish.Charts;
import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.Nadi;
import guravenamah.jyotish.model.Nakshatra;
import guravenamah.jyotish.model.Rashi;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class NadiMatchTest {

    /** The pairs of nakshatras in Rath's examples. */
    @Test
    void rathsExamples() {
        NadiMatch antya = new NadiMatch(Nakshatra.UTTARA_ASHADHA, Nakshatra.SWATI);
        assertFalse(antya.balanced());
        assertEquals(Nadi.ANTYA, antya.husband().nadi());
        assertEquals(Dominance.WIFE, antya.dominance());
        assertEquals(List.of(NadiEffect.WASTE, NadiEffect.WHIMSICAL_ATTITUDES), antya.effects());

        NadiMatch adya = new NadiMatch(Nakshatra.PUNARVASU, Nakshatra.MULA);
        assertEquals(Nadi.ADYA, adya.wife().nadi());
        assertEquals(Dominance.HUSBAND, adya.dominance());

        NadiMatch balanced = new NadiMatch(Nakshatra.HASTA, Nakshatra.UTTARA_BHADRAPADA);
        assertTrue(balanced.balanced());
        assertNull(balanced.dominance());
        assertEquals(List.of(), balanced.effects());
    }

    @Test
    void everyPair() {
        int imbalanced = 0;
        Set<NadiEffect> seen = EnumSet.noneOf(NadiEffect.class);
        for (Nakshatra h : Nakshatra.values()) {
            for (Nakshatra w : Nakshatra.values()) {
                NadiMatch m = new NadiMatch(h, w);
                assertEquals(h.nadi() != w.nadi(), m.balanced());
                assertEquals(m.balanced(), m.dominance() == null, h + " " + w);
                assertEquals(m.balanced(), m.effects().isEmpty(), h + " " + w);
                seen.addAll(m.effects());
                // The shared nadi says who dominates; exchanging the two nakshatras changes nothing.
                assertEquals(m.dominance(), new NadiMatch(w, h).dominance());
                if (!m.balanced()) imbalanced++;
            }
        }
        assertEquals(3 * 9 * 9, imbalanced);
        assertEquals(EnumSet.allOf(NadiEffect.class), seen, "every effect belongs to a nadi");
    }

    /** From charts it is the Moon's nakshatra that counts, not the lagna's. */
    @Test
    void chartsAreReadFromTheMoon() {
        Chart husband = Charts.lagna(Rashi.ARIES, 1).put(Graha.MOON, Rashi.TAURUS, 24).chart();   // Mrigashira; lagna Ashwini
        Chart wife = Charts.lagna(Rashi.ARIES, 1).put(Graha.MOON, Rashi.CANCER, 5).chart();       // Pushya; lagna Ashwini
        NadiMatch m = NadiMatch.of(husband, wife);
        assertEquals(new NadiMatch(Nakshatra.MRIGASHIRA, Nakshatra.PUSHYA), m);
        assertEquals(Nadi.MADHYA, m.husband().nadi());
        assertEquals(Dominance.CONTESTED, m.dominance());

        Chart other = Charts.lagna(Rashi.ARIES, 1).put(Graha.MOON, Rashi.CANCER, 20).chart();     // Ashlesha, antya
        assertTrue(NadiMatch.of(husband, other).balanced());
    }
}
