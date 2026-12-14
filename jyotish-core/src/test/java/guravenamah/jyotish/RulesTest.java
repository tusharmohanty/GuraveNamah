package guravenamah.jyotish;

import guravenamah.jyotish.model.Aspect;
import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Conventions;
import guravenamah.jyotish.model.Dignity;
import guravenamah.jyotish.model.Lordship;
import guravenamah.jyotish.model.Longitude;
import guravenamah.jyotish.model.Nakshatra;
import guravenamah.jyotish.model.Rashi;
import guravenamah.jyotish.model.Relationship;
import guravenamah.jyotish.model.Varga;
import org.junit.jupiter.api.Test;

import java.util.List;

import static guravenamah.jyotish.model.Graha.*;
import static org.junit.jupiter.api.Assertions.*;

/** Rulebook rules on hand-made charts (no ephemeris needed). */
class RulesTest {
    private final Parashari p = Parashari.create(Conventions.PROJECT);

    @Test
    void longitudeBreakdown() {
        Longitude l = Longitude.of(Rashi.ARIES, 27, 35, 46);
        assertEquals(Rashi.ARIES, l.rashi());
        assertEquals(Nakshatra.KRITTIKA, l.nakshatra());
        assertEquals(1, l.pada());
        assertEquals(SUN, l.nakshatra().lord());
        assertEquals(Rashi.SCORPIO, Rashi.TAURUS.plus(7));
        assertEquals(7, Rashi.TAURUS.countTo(Rashi.SCORPIO));
    }

    @Test
    void housesAndOwnership() {
        Chart c = Charts.lagna(Rashi.SCORPIO, 0.8).put(JUPITER, Rashi.CANCER, 26).chart();
        assertEquals(9, c.houseOf(JUPITER));
        assertEquals(Rashi.CANCER, c.bhava(9).rashi());
        assertEquals(List.of(2, 5), c.housesOwnedBy(JUPITER));
        // Co-lords (confirmed/lordship.md): Rahu owns Aquarius and Virgo, here the 4th and 11th; Ketu owns Scorpio,
        // the lagna
        assertEquals(List.of(4, 11), c.housesOwnedBy(RAHU));
        assertEquals(List.of(1), c.housesOwnedBy(KETU));
        assertTrue(c.bhava(9).occupants().contains(JUPITER));
    }

    @Test
    void dignityOverlaps() {
        // Mercury in Virgo: exalted 0-15, moolatrikona 15-20, own 20-30.
        assertEquals(Dignity.EXALTED, dignityOf(MERCURY, Rashi.VIRGO, 10));
        assertEquals(Dignity.MOOLATRIKONA, dignityOf(MERCURY, Rashi.VIRGO, 17));
        assertEquals(Dignity.OWN_SIGN, dignityOf(MERCURY, Rashi.VIRGO, 25));
        // Moon in Taurus: exalted 0-3, moolatrikona 3-30.
        assertEquals(Dignity.EXALTED, dignityOf(MOON, Rashi.TAURUS, 2));
        assertEquals(Dignity.MOOLATRIKONA, dignityOf(MOON, Rashi.TAURUS, 10));
        // Sun: Leo 0-20 moolatrikona, 20-30 own; Libra debilitated.
        assertEquals(Dignity.MOOLATRIKONA, dignityOf(SUN, Rashi.LEO, 5));
        assertEquals(Dignity.OWN_SIGN, dignityOf(SUN, Rashi.LEO, 25));
        assertEquals(Dignity.DEBILITATED, dignityOf(SUN, Rashi.LIBRA, 25));
        // Nodes follow the project convention (confirmed/node-dignities.md): Rahu exalted in Gemini,
        // debilitated in Sagittarius, moolatrikona Virgo, own signs Aquarius and Virgo; Ketu exalted in Scorpio (also
        // his own sign: exaltation comes first), debilitated in Taurus, moolatrikona Pisces.
        assertEquals(Dignity.EXALTED, dignityOf(RAHU, Rashi.GEMINI, 12));
        assertEquals(Dignity.DEBILITATED, dignityOf(RAHU, Rashi.SAGITTARIUS, 12));
        assertEquals(Dignity.MOOLATRIKONA, dignityOf(RAHU, Rashi.VIRGO, 2));
        assertEquals(Dignity.OWN_SIGN, dignityOf(RAHU, Rashi.AQUARIUS, 12));
        assertEquals(Dignity.EXALTED, dignityOf(KETU, Rashi.SCORPIO, 12));
        assertEquals(Dignity.DEBILITATED, dignityOf(KETU, Rashi.TAURUS, 12));
        assertEquals(Dignity.MOOLATRIKONA, dignityOf(KETU, Rashi.PISCES, 2));
        // The classical alternative (BPHS 47.34-39, SC 16.1): Taurus/Scorpio, no node moolatrikona.
        var classical = Parashari.create(new Conventions(false, Conventions.NodeAspects.FIFTH_SEVENTH_NINTH,
                Conventions.NodeExaltation.TAURUS_SCORPIO, Conventions.BrightMoon.MORE_THAN_72_DEG_FROM_SUN, false,
                Conventions.GRAHANA_SAME_SIGN, Conventions.KartariNature.NATURAL));
        assertEquals(Dignity.EXALTED,
                classical.dignity().dignity(Charts.lagna(Rashi.ARIES, 1).put(RAHU, Rashi.TAURUS, 12).chart(), RAHU));
        assertNotEquals(Dignity.MOOLATRIKONA,
                classical.dignity().dignity(Charts.lagna(Rashi.ARIES, 1).put(RAHU, Rashi.VIRGO, 2).chart(), RAHU));
    }

    private Dignity dignityOf(guravenamah.jyotish.model.Graha g, Rashi r, double deg) {
        return p.dignity().dignity(Charts.lagna(Rashi.ARIES, 1).put(g, r, deg).chart(), g);
    }

    @Test
    void compoundFriendship() {
        // Sun counts Jupiter a natural friend. Jupiter 2nd from Sun: temporary friend -> great friend.
        Chart c = Charts.lagna(Rashi.ARIES, 1).put(SUN, Rashi.ARIES, 5).put(JUPITER, Rashi.TAURUS, 5).chart();
        assertEquals(Relationship.Compound.GREAT_FRIEND, p.relationships().compound(c, SUN, JUPITER));
        // Jupiter 7th from Sun: temporary enemy -> neutral.
        c = Charts.lagna(Rashi.ARIES, 1).put(SUN, Rashi.ARIES, 5).put(JUPITER, Rashi.LIBRA, 5).chart();
        assertEquals(Relationship.Compound.NEUTRAL, p.relationships().compound(c, SUN, JUPITER));
        // Friendship is not always mutual: Mars counts the Moon a friend, the Moon counts Mars neutral.
        assertEquals(Relationship.Natural.FRIEND, p.relationships().natural(MARS, MOON));
        assertEquals(Relationship.Natural.NEUTRAL, p.relationships().natural(MOON, MARS));
    }

    @Test
    void aspects() {
        // Saturn in house 1: his 3rd and 10th are special full aspects; 4th and 5th stay partial.
        Chart c = Charts.lagna(Rashi.ARIES, 1).put(SATURN, Rashi.ARIES, 5).put(MARS, Rashi.ARIES, 6)
                .put(RAHU, Rashi.ARIES, 7).chart();
        List<Aspect> sat = p.aspects().aspectsCastBy(c, SATURN);
        assertEquals(1.0, find(sat, 3).strength());
        assertTrue(find(sat, 3).special());
        assertEquals(1.0, find(sat, 10).strength());
        assertEquals(1.0, find(sat, 7).strength());
        assertEquals(0.5, find(sat, 5).strength());
        assertEquals(0.75, find(sat, 4).strength());
        // Mars: 4, 7, 8 full; 3 and 10 quarter.
        List<Aspect> mars = p.aspects().aspectsCastBy(c, MARS);
        assertEquals(1.0, find(mars, 8).strength());
        assertEquals(0.25, find(mars, 10).strength());
        // Rahu: 5th, 7th and 9th under project conventions.
        List<Aspect> rahu = p.aspects().aspectsCastBy(c, RAHU);
        assertEquals(List.of(5, 7, 9), rahu.stream().map(Aspect::distance).sorted().toList());
        assertTrue(rahu.stream().allMatch(a -> a.strength() == 1.0));
    }

    private static Aspect find(List<Aspect> list, int house) {
        return list.stream().filter(a -> a.house() == house).findFirst().orElseThrow();
    }

    @Test
    void lordshipByLagna() {
        // Taurus: Saturn rules 9 and 10, yogakaraka; BPHS ch. 34 v. 23 names him auspicious.
        Lordship sat = p.lordship().lordship(Charts.lagna(Rashi.TAURUS, 1).chart(), SATURN);
        assertEquals(List.of(9, 10), sat.houses());
        assertTrue(sat.has(Lordship.Role.YOGAKARAKA));
        assertEquals(Lordship.FunctionalNature.BENEFIC, sat.nature());
        // Taurus: the lagna lord Venus (1, 6) is named among the malefics (v. 23), overriding the general rule.
        assertEquals(Lordship.FunctionalNature.MALEFIC,
                p.lordship().lordship(Charts.lagna(Rashi.TAURUS, 1).chart(), VENUS).nature());
        // Cancer: Mars (5, 10) yogakaraka.
        Lordship mars = p.lordship().lordship(Charts.lagna(Rashi.CANCER, 1).chart(), MARS);
        assertTrue(mars.has(Lordship.Role.YOGAKARAKA));
        assertEquals(Lordship.FunctionalNature.BENEFIC, mars.nature());
        // Aries, Moon (4th lord) is not named: general rule gives a kendra lord neutral.
        assertEquals(Lordship.FunctionalNature.NEUTRAL,
                p.lordship().lordship(Charts.lagna(Rashi.ARIES, 1).chart(), MOON).nature());
        // Maraka tag: lords of 2 and 7. Aries: Venus rules 2 and 7.
        assertTrue(p.lordship().lordship(Charts.lagna(Rashi.ARIES, 1).chart(), VENUS).has(Lordship.Role.MARAKA));
    }

    @Test
    void navamsa() {
        // Tilak (Santhanam Vol 1 p. 379): Moon Pisces 17°41' -> Sagittarius navamsa; Mars Libra 3°42' -> Scorpio.
        Chart c = Charts.lagna(Rashi.CANCER, 16.06).put(MOON, Rashi.PISCES, 17.69).put(MARS, Rashi.LIBRA, 3.69)
                .put(MERCURY, Rashi.GEMINI, 21.06).chart();
        var d9 = p.vargas().varga(c, Varga.D9);
        assertEquals(Rashi.SAGITTARIUS, d9.sign(MOON));
        assertEquals(Rashi.SCORPIO, d9.sign(MARS));
        assertEquals(Rashi.ARIES, d9.sign(MERCURY));
    }

    @Test
    void brightMoonRules() {
        // Sun at Aries 0°. Moon elongations: 45 (waxing crescent), 100 (waxing gibbous), 200 (waning gibbous),
        // 300 (waning crescent).
        double[] elong = {45, 100, 200, 300};
        boolean[] shukla = {true, true, false, false};
        boolean[] ashtami = {false, true, true, false};
        boolean[] beyond72 = {false, true, true, false};
        Parashari pk = Parashari.create(Conventions.PROJECT.withBrightMoon(Conventions.BrightMoon.SHUKLA_PAKSHA));
        Parashari as = Parashari.create(Conventions.PROJECT.withBrightMoon(Conventions.BrightMoon.ASHTAMI_TO_ASHTAMI));
        Parashari sv = Parashari.create(Conventions.PROJECT.withBrightMoon(Conventions.BrightMoon.MORE_THAN_72_DEG_FROM_SUN));
        for (int i = 0; i < elong.length; i++) {
            Longitude m = new Longitude(elong[i]);
            Chart c = Charts.lagna(Rashi.ARIES, 1).put(SUN, Rashi.ARIES, 0).put(MOON, m.rashi(), m.degreeInSign()).chart();
            assertEquals(shukla[i], pk.nature().isBenefic(c, MOON), "shukla " + elong[i]);
            assertEquals(ashtami[i], as.nature().isBenefic(c, MOON), "ashtami " + elong[i]);
            assertEquals(beyond72[i], sv.nature().isBenefic(c, MOON), "72 " + elong[i]);
        }
        // Where the 72° and Ashtami rules part: 80° (and 280°) counts under 72° only.
        Chart c80 = Charts.lagna(Rashi.ARIES, 1).put(SUN, Rashi.ARIES, 0).put(MOON, Rashi.GEMINI, 20).chart();
        assertTrue(sv.nature().isBenefic(c80, MOON));
        assertFalse(as.nature().isBenefic(c80, MOON));
        assertEquals(Conventions.BrightMoon.MORE_THAN_72_DEG_FROM_SUN, Conventions.PROJECT.brightMoon());
    }
}
