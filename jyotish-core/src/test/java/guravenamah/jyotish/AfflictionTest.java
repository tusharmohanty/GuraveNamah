package guravenamah.jyotish;

import guravenamah.jyotish.model.Afflictions;
import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Conventions;
import guravenamah.jyotish.model.NeechaBhanga;
import guravenamah.jyotish.model.Rashi;
import org.junit.jupiter.api.Test;

import static guravenamah.jyotish.model.Graha.*;
import static guravenamah.jyotish.model.NeechaBhanga.Rule.*;
import static org.junit.jupiter.api.Assertions.*;

class AfflictionTest {
    private final Parashari p = Parashari.standard();

    @Test
    void neechaBhangaSunInLibra() {
        // Sun debilitated in Libra, lagna Aries. D = Venus, E = Mars, X = Saturn.
        Chart c = Charts.lagna(Rashi.ARIES, 1)
                .put(SUN, Rashi.LIBRA, 10)          // 7th: itself in a kendra (NB6)
                .put(VENUS, Rashi.CANCER, 5)        // 4th: dispositor in kendra (NB1)
                .put(MARS, Rashi.SAGITTARIUS, 5)    // 9th: not a kendra
                .put(SATURN, Rashi.GEMINI, 5)       // 3rd
                .put(MOON, Rashi.LEO, 5)
                .chart();
        NeechaBhanga nb = p.neechaBhanga().neechaBhanga(c, SUN);
        assertTrue(nb.debilitated());
        assertTrue(nb.met().contains(NB1_DISPOSITOR_IN_KENDRA));
        assertTrue(nb.met().contains(NB6_IN_KENDRA));
        assertFalse(nb.met().contains(NB2_EXALTATION_LORD_IN_KENDRA));
        // Saturn in Gemini: 3rd from lagna, 11th from the Moon. Not a kendra either way.
        assertFalse(nb.met().contains(NB3_EXALTED_PLANET_IN_KENDRA));
        // Venus (Cancer) and Mars (Sagittarius) are 6th from each other: no NB4.
        assertFalse(nb.met().contains(NB4_LORDS_MUTUAL_KENDRA));
        // Venus in Cancer aspects Capricorn only (7th): not the Sun.
        assertFalse(nb.met().contains(NB5_DISPOSITOR_ASPECTS));
        assertTrue(nb.cancelled());
        // Not debilitated: nothing to cancel.
        assertFalse(p.neechaBhanga().neechaBhanga(c, VENUS).debilitated());
    }

    @Test
    void neechaBhangaOnlyFlags() {
        // Mars debilitated in Cancer, lagna Aries -> 4th house: NB6 holds. Make it retrograde for NB9.
        Chart c = Charts.lagna(Rashi.ARIES, 1).put(MARS, Rashi.CANCER, 10, -0.2).chart();
        NeechaBhanga nb = p.neechaBhanga().neechaBhanga(c, MARS);
        assertTrue(nb.met().contains(NB9_RETROGRADE));
        assertTrue(nb.met().contains(NB6_IN_KENDRA));
    }

    @Test
    void combustion() {
        Chart c = Charts.lagna(Rashi.ARIES, 1).put(SUN, Rashi.TAURUS, 10).put(MERCURY, Rashi.TAURUS, 20)
                .put(VENUS, Rashi.TAURUS, 25).put(JUPITER, Rashi.SCORPIO, 10).put(RAHU, Rashi.TAURUS, 11).chart();
        Afflictions.Combustion merc = p.afflictions().afflictions(c, MERCURY).combustion();
        assertTrue(merc.combust());                 // 10° < 14°
        assertEquals(10, merc.distance(), 1e-9);
        assertFalse(p.afflictions().afflictions(c, VENUS).combustion().combust());   // 15° > 10°
        assertEquals(1.0, p.afflictions().afflictions(c, JUPITER).combustion().rayFactor(), 1e-9);
        assertFalse(p.afflictions().afflictions(c, RAHU).combustion().combust());    // nodes never combust
        // Retrograde Mercury has the smaller 12° orb.
        Chart r = Charts.lagna(Rashi.ARIES, 1).put(SUN, Rashi.TAURUS, 10).put(MERCURY, Rashi.TAURUS, 23, -0.5).chart();
        assertFalse(p.afflictions().afflictions(r, MERCURY).combustion().combust());  // 13° > 12°
    }

    @Test
    void kartari() {
        // Lagna Aries hemmed: Saturn in Pisces (12th), Mars in Taurus (2nd).
        Chart c = Charts.lagna(Rashi.ARIES, 1).put(SATURN, Rashi.PISCES, 5).put(MARS, Rashi.TAURUS, 5)
                .put(JUPITER, Rashi.LEO, 5).put(VENUS, Rashi.LEO, 6).put(MERCURY, Rashi.LEO, 7)
                .put(SUN, Rashi.LEO, 8).put(MOON, Rashi.LEO, 9).put(RAHU, Rashi.LEO, 10).put(KETU, Rashi.AQUARIUS, 10)
                .chart();
        assertTrue(p.afflictions().kartariOnHouse(c, 1).papa());
        assertFalse(p.afflictions().kartariOnHouse(c, 1).shubha());
        // Strict reading needs the 2nd-house malefic retrograde: Mars here is direct.
        Parashari strict = Parashari.create(new Conventions(false, Conventions.NodeAspects.SEVENTH_ONLY,
                Conventions.NodeExaltation.TAURUS_SCORPIO, Conventions.BrightMoon.SHUKLA_PAKSHA, true, Conventions.GRAHANA_SAME_SIGN,
                Conventions.KartariNature.NATURAL));
        assertFalse(strict.afflictions().kartariOnHouse(c, 1).papa());
    }

    @Test
    void maranaKarakaSthanaAndKendradhipati() {
        // Lagna Gemini: Jupiter owns 7 and 10 (kendras, no trikona) -> kendradhipati dosha; in the 3rd -> MKS.
        Chart c = Charts.lagna(Rashi.GEMINI, 1).put(JUPITER, Rashi.LEO, 5).chart();
        Afflictions a = p.afflictions().afflictions(c, JUPITER);
        assertTrue(a.mks().inMks());
        assertEquals(3, a.mks().house());
        assertTrue(a.kendradhipati().present());
        assertEquals(3 * 3 + 3, a.kendradhipati().severity());
        // Lagna Cancer: Mars owns 5 and 10, a yogakaraka -> no kendradhipati concern (Mars is not a benefic anyway);
        // Venus owns 4 and 11 -> dosha, severity 4*3+1.
        Chart k = Charts.lagna(Rashi.CANCER, 1).chart();
        assertEquals(13, p.afflictions().afflictions(k, VENUS).kendradhipati().severity());
        assertFalse(p.afflictions().afflictions(k, MARS).kendradhipati().present());
    }

    @Test
    void naturalNature() {
        // Moon 90° ahead of the Sun: waxing -> benefic. Mercury alone with Saturn -> malefic.
        Chart c = Charts.lagna(Rashi.ARIES, 1).put(SUN, Rashi.ARIES, 0).put(MOON, Rashi.CANCER, 0)
                .put(MERCURY, Rashi.LEO, 5).put(SATURN, Rashi.LEO, 6).chart();
        assertTrue(p.nature().isBenefic(c, MOON));
        assertTrue(p.nature().isMalefic(c, MERCURY));
    }

    @Test
    void grahanaDosha() {
        // Sun in Leo 25° with Rahu in Leo 2° (23° apart, same sign). Moon in Taurus, no node there.
        Chart c = Charts.lagna(Rashi.ARIES, 1)
                .put(SUN, Rashi.LEO, 25)
                .put(MOON, Rashi.TAURUS, 10)
                .put(RAHU, Rashi.LEO, 2, -0.05)
                .put(KETU, Rashi.AQUARIUS, 2, -0.05)
                .put(MARS, Rashi.ARIES, 5)
                .chart();
        Afflictions.Grahana sun = p.afflictions().afflictions(c, SUN).grahana();
        assertEquals(RAHU, sun.node());
        assertTrue(sun.sameSign());
        assertTrue(sun.present());                 // project default: same sign
        assertEquals(23, sun.distance(), 1e-9);
        Afflictions.Grahana moon = p.afflictions().afflictions(c, MOON).grahana();
        assertFalse(moon.present());                // Moon in Taurus: no node there
        assertEquals(RAHU, moon.node());            // nearer node: Rahu 82° away, Ketu 98°
        assertEquals(82, moon.distance(), 1e-9);
        assertSame(Afflictions.Grahana.NOT_APPLICABLE, p.afflictions().afflictions(c, MARS).grahana());

        // Degree orb instead: 10° catches neither; 25° catches the Sun across 23°.
        Parashari tight = Parashari.create(Conventions.PROJECT.withGrahanaOrb(10));
        assertFalse(tight.afflictions().afflictions(c, SUN).grahana().present());
        Parashari wide = Parashari.create(Conventions.PROJECT.withGrahanaOrb(25));
        assertTrue(wide.afflictions().afflictions(c, SUN).grahana().present());
    }

    @Test
    void partialKartariAroundTheMoon() {
        // Moon in the lagna (Aries), Saturn in the 12th (Pisces), the 2nd (Taurus) empty: partial papa kartari.
        Chart c = Charts.lagna(Rashi.ARIES, 1)
                .put(MOON, Rashi.ARIES, 10).put(SATURN, Rashi.PISCES, 10)
                .put(SUN, Rashi.LEO, 1).put(MARS, Rashi.LEO, 2).put(MERCURY, Rashi.LEO, 3).put(JUPITER, Rashi.LEO, 4)
                .put(VENUS, Rashi.LEO, 5).put(RAHU, Rashi.VIRGO, 5, -0.05).put(KETU, Rashi.PISCES, 5, -0.05)
                .chart();
        Afflictions.Kartari k = p.afflictions().afflictions(c, MOON).kartari();
        assertFalse(k.papa());
        assertEquals(1, k.papaSides());
        assertTrue(k.partialPapa());
        // Add Mars in the 2nd: full papa kartari.
        Chart full = Charts.lagna(Rashi.ARIES, 1)
                .put(MOON, Rashi.ARIES, 10).put(SATURN, Rashi.PISCES, 10).put(MARS, Rashi.TAURUS, 3)
                .put(SUN, Rashi.LEO, 1).put(MERCURY, Rashi.LEO, 3).put(JUPITER, Rashi.LEO, 4)
                .put(VENUS, Rashi.LEO, 5).put(RAHU, Rashi.VIRGO, 5, -0.05).put(KETU, Rashi.PISCES, 5, -0.05)
                .chart();
        Afflictions.Kartari kf = p.afflictions().afflictions(full, MOON).kartari();
        assertTrue(kf.papa());
        assertEquals(2, kf.papaSides());
        assertFalse(kf.partialPapa());
    }

    @Test
    void nodeAspectsDefaultFiveSevenNine() {
        assertEquals(Conventions.NodeAspects.FIFTH_SEVENTH_NINTH, Conventions.PROJECT.nodeAspects());
        assertEquals(1.0, guravenamah.jyotish.rules.AspectRules.strength(RAHU, 5, Conventions.PROJECT));
        assertEquals(1.0, guravenamah.jyotish.rules.AspectRules.strength(KETU, 9, Conventions.PROJECT));
        assertEquals(0.0, guravenamah.jyotish.rules.AspectRules.strength(RAHU, 4, Conventions.PROJECT));
    }
}
