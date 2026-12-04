package guravenamah.jyotish;

import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Conventions;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.Rashi;
import guravenamah.jyotish.model.Yogas;
import guravenamah.jyotish.model.Yogas.MahapurushaName;
import org.junit.jupiter.api.Test;

import static guravenamah.jyotish.model.Graha.*;
import static org.junit.jupiter.api.Assertions.*;

/** Pancha Mahapurusha yogas, vargottama and the kartari nature switch, on synthetic charts. */
class YogaTest {
    static final Parashari P = Parashari.standard();

    /** Libra lagna with every graha parked in Aquarius (5th), away from the 12th and 2nd. */
    static Charts.Fixed libra() {
        Charts.Fixed f = Charts.lagna(Rashi.LIBRA, 1);
        for (Graha g : Graha.values()) f.put(g, Rashi.AQUARIUS, 20);
        return f.put(KETU, Rashi.LEO, 20);
    }

    @Test
    void hamsaAndSasaFromLagna() {
        // Jupiter exalted in Cancer (10th), Saturn own sign in Capricorn (4th): BPHS 75.1-2.
        Chart c = libra().put(JUPITER, Rashi.CANCER, 10).put(SATURN, Rashi.CAPRICORN, 10).chart();
        Yogas y = P.yogas().yogas(c);
        var formed = y.formed();
        assertEquals(2, formed.size());
        var hamsa = formed.stream().filter(m -> m.name() == MahapurushaName.HAMSA).findFirst().orElseThrow();
        assertEquals(10, hamsa.house());
        assertTrue(hamsa.exalted());
        assertTrue(formed.stream().anyMatch(m -> m.name() == MahapurushaName.SASA && !m.exalted()));
    }

    @Test
    void notInKendraNoYoga() {
        // Jupiter own sign in Pisces is the 6th from Libra: no Hamsa. Moon in Pisces puts it in a kendra
        // from the Moon, which is reported as the variant only.
        Chart c = libra().put(JUPITER, Rashi.PISCES, 10).put(MOON, Rashi.PISCES, 20).chart();
        Yogas y = P.yogas().yogas(c);
        assertTrue(y.formed().isEmpty());
        assertEquals(1, y.mahapurusha().size());
        assertTrue(y.mahapurusha().get(0).fromMoon());
        // Venus in Libra in the lagna (own sign) forms Malavya.
        Chart v = libra().put(VENUS, Rashi.LIBRA, 5).chart();
        assertEquals(MahapurushaName.MALAVYA, P.yogas().yogas(v).formed().get(0).name());
    }

    @Test
    void vargottama() {
        // Leo 13°20'-16°40' is the Leo navamsa; Libra 0°-3°20' the Libra navamsa.
        Chart c = libra().put(SATURN, Rashi.LEO, 15).put(MARS, Rashi.LEO, 17).chart();
        Yogas y = P.yogas().yogas(c);
        assertTrue(y.isVargottama(SATURN));
        assertFalse(y.isVargottama(MARS));
        assertTrue(y.lagnaVargottama());
    }

    @Test
    void kartariNatureSwitch() {
        Parashari functional = Parashari.create(Conventions.PROJECT.withKartariNature(Conventions.KartariNature.FUNCTIONAL));
        // Saturn (yogakaraka for Libra) in the 12th, Mars in the 2nd.
        Chart c = libra().put(SATURN, Rashi.VIRGO, 10).put(MARS, Rashi.SCORPIO, 10).chart();
        // A yogakaraka is always a benefic, under either setting: no papa kartari.
        var natural = P.afflictions().kartariOnHouse(c, 1);
        assertFalse(natural.papa());
        assertEquals(1, natural.papaSides());
        assertEquals(1, natural.shubhaSides());
        // Sun (11th lord, natural malefic) in place of Saturn forms it.
        Chart sun = libra().put(SUN, Rashi.VIRGO, 10).put(MARS, Rashi.SCORPIO, 10).chart();
        assertTrue(P.afflictions().kartariOnHouse(sun, 1).papa());
        var byLagna = functional.afflictions().kartariOnHouse(c, 1);
        assertFalse(byLagna.papa());
        assertEquals(1, byLagna.papaSides());
        assertEquals(1, byLagna.shubhaSides());
        // Jupiter (3rd and 6th lord) in the 12th, Mercury (9th lord) in the 2nd.
        Chart j = libra().put(JUPITER, Rashi.VIRGO, 10).put(MERCURY, Rashi.SCORPIO, 10).chart();
        assertTrue(P.afflictions().kartariOnHouse(j, 1).shubha());
        var jf = functional.afflictions().kartariOnHouse(j, 1);
        assertFalse(jf.shubha());
        assertEquals(1, jf.papaSides());
    }
}
