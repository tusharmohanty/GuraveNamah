package guravenamah.jyotish.activation;

import guravenamah.jyotish.Parashari;
import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Dignity;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.Lordship;
import guravenamah.jyotish.model.Rashi;
import guravenamah.jyotish.rules.AspectRules;
import guravenamah.jyotish.rules.DignityRules;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;

import static guravenamah.jyotish.activation.AntardashaRules.Part.*;
import static guravenamah.jyotish.activation.AntardashaRules.Theme.*;
import static guravenamah.jyotish.model.Graha.*;

/**
 * What an antardasha brings, as BPHS states it for each pair of dasha and antardasha lords: a condition on the
 * antardasha lord, the results it brings, whether BPHS counts them good, and the part of the antardasha they come
 * in. [BPHS] chapters 56 (antardashas in Jupiter's dasha) and 57 (in Saturn's), verse numbers as in R. Santhanam's
 * translation, read against a second English translation. The results are paraphrased as themes, each mapped to
 * the houses that signify it; the mapping is [Commentary]. Remedies, and conditions on transits (57.24-27 on
 * Jupiter and Saturn in transit), are left out. Other dashas are not encoded yet.
 *
 * <p>Reading of the conditions: a list of places joined by "or" is one condition; "in a kendra ... associated
 * with or aspected by benefics" needs both. "Weak" is debilitated, combust or in an enemy's sign, and for the
 * Moon also dark (not a natural benefic under the chart's conventions); "strong" is exalted, own sign,
 * moolatrikona or vargottama. "Full" Moon is within 60° of full [Invented].
 */
final class AntardashaRules {
    private AntardashaRules() {
    }

    /** A result BPHS names, and the houses that signify it. */
    enum Theme {
        POSITION("position and honour", 10), WEALTH("wealth", 2, 11), VEHICLES("vehicles", 4),
        LAND("house and land", 4), WIFE("marriage and wife", 7), CHILDREN("children", 5), FAMILY("family", 2),
        FORTUNE("fortune and dharma", 9), LEARNING("learning", 5), PARENTS("parents", 4, 9), HEALTH("health", 1),
        COURAGE("courage", 3), FRIENDS("friends", 11), KINSMEN("kinsmen", 3),
        ILLNESS("illness", 6, 1), DANGER("danger to life", 8), EXPENSE("expenditure", 12),
        LOSS_OF_WEALTH("loss of wealth", 2), ABROAD("travel abroad", 12), LOSS_OF_LAND("loss of house or land", 4),
        LOSS_OF_POSITION("loss of position", 10), QUARRELS("quarrels and enemies", 6), MENTAL("mental agony", 4),
        SEPARATION("separation from wife or children", 7, 5), CONFINEMENT("confinement", 12);

        final String label;
        final int[] houses;

        Theme(String label, int... houses) {
            this.label = label;
            this.houses = houses;
        }
    }

    /** Part of the antardasha the results come in, by thirds. */
    enum Part {
        WHOLE, START, MIDDLE, END, MIDDLE_END;

        boolean covers(double fraction) {
            return switch (this) {
                case WHOLE -> true;
                case START -> fraction < 1 / 3.0;
                case MIDDLE -> fraction >= 1 / 3.0 && fraction < 2 / 3.0;
                case END -> fraction >= 2 / 3.0;
                case MIDDLE_END -> fraction >= 1 / 3.0;
            };
        }
    }

    /**
     * @param verses chapter and verses, e.g. "57.24-27"
     * @param when   the condition, paraphrased, said of the antardasha lord
     * @param good   whether BPHS counts the results good
     */
    record Rule(Graha dasha, Graha antar, String verses, String when, Predicate<Ctx> test, boolean good, Part part,
                List<Theme> themes) {
    }

    static final List<Rule> RULES = new ArrayList<>();

    private static void good(Graha d, Graha a, String verses, String when, Predicate<Ctx> test, Part part, Theme... t) {
        RULES.add(new Rule(d, a, verses, when, test, true, part, List.of(t)));
    }

    private static void bad(Graha d, Graha a, String verses, String when, Predicate<Ctx> test, Part part, Theme... t) {
        RULES.add(new Rule(d, a, verses, when, test, false, part, List.of(t)));
    }

    /**
     * Whether a rule holds for this antardasha only because of the lord's dignity: exalted, moolatrikona or own sign,
     * in the birth chart or the navamsa. It holds as read, and not when the chart is read without dignity.
     */
    static boolean onDignityAlone(Rule r, Ctx x) {
        return r.test().test(x) && !r.test().test(x.withoutDignity());
    }

    /** The rules whose condition holds for this pair of lords, in verse order. */
    static List<Rule> matching(Ctx x) {
        List<Rule> out = new ArrayList<>();
        for (Rule r : RULES) if (r.dasha() == x.md && r.antar() == x.ad && r.test().test(x)) out.add(r);
        return out;
    }

    static {
        // ---- Chapter 56: antardashas in Jupiter's dasha ----
        good(JUPITER, JUPITER, "56.1-3", "exalted, in its own sign, a kendra or a trikona",
                x -> x.exalted() || x.own() || x.kendra() || x.trikona(), WHOLE,
                POSITION, WEALTH, VEHICLES, LAND, FORTUNE, WIFE, CHILDREN);
        bad(JUPITER, JUPITER, "56.4-5", "debilitated (also in the navamsa) or in the 6th, 8th or 12th",
                x -> x.debilitated() || x.debilitatedNavamsa() || x.in(6, 8, 12), WHOLE,
                QUARRELS, LOSS_OF_POSITION, DANGER, SEPARATION, LOSS_OF_WEALTH);
        bad(JUPITER, JUPITER, "56.6-7", "lord of the 2nd or 7th", x -> x.lordOf(2, 7), WHOLE, ILLNESS);

        good(JUPITER, SATURN, "56.8-11", "exalted, in its own sign, or strong in a kendra or trikona",
                x -> x.exalted() || x.own() || ((x.kendra() || x.trikona()) && x.strong()), WHOLE,
                POSITION, WEALTH, VEHICLES, CHILDREN, FRIENDS);
        bad(JUPITER, SATURN, "56.12-14", "in the 6th, 8th or 12th, combust, or in an enemy's sign",
                x -> x.in(6, 8, 12) || x.combust() || x.enemySign(), WHOLE,
                LOSS_OF_WEALTH, ILLNESS, MENTAL, SEPARATION, LOSS_OF_POSITION, QUARRELS);
        good(JUPITER, SATURN, "56.15", "in a kendra, trikona, the 11th or 2nd from the dasha lord",
                x -> x.fromDasha(1, 4, 7, 10, 5, 9, 11, 2), WHOLE, LAND, CHILDREN, WEALTH);
        bad(JUPITER, SATURN, "56.16-17", "6th, 8th or 12th from the dasha lord, or with a malefic",
                x -> x.fromDasha(6, 8, 12) || x.withMalefic(), WHOLE, LOSS_OF_WEALTH, QUARRELS, ILLNESS);
        bad(JUPITER, SATURN, "56.18-19", "lord of the 2nd or 7th", x -> x.lordOf(2, 7), WHOLE, DANGER);

        good(JUPITER, MERCURY, "56.20-21", "exalted, in its own sign, a kendra or trikona, or with the dasha lord",
                x -> x.exalted() || x.own() || x.kendra() || x.trikona() || x.withDashaLord(), WHOLE,
                WEALTH, HEALTH, POSITION, VEHICLES);
        bad(JUPITER, MERCURY, "56.22", "aspected by Mars", x -> x.aspectedBy(MARS), WHOLE,
                QUARRELS, LOSS_OF_WEALTH, ILLNESS);
        good(JUPITER, MERCURY, "56.23-24", "in a kendra, the 5th or 9th from the dasha lord, or exalted",
                x -> x.fromDasha(1, 4, 7, 10, 5, 9) || x.exalted(), WHOLE, WEALTH, PARENTS, VEHICLES);
        bad(JUPITER, MERCURY, "56.25-26", "6th, 8th or 12th from the dasha lord, or with a malefic and no benefic aspect",
                x -> x.fromDasha(6, 8, 12) || (x.withMalefic() && !x.aspectedByBenefic()), WHOLE,
                LOSS_OF_WEALTH, ABROAD, DANGER, ILLNESS);
        bad(JUPITER, MERCURY, "56.27-28", "with malefics in the 6th, 8th or 12th",
                x -> x.withMalefic() && x.in(6, 8, 12), WHOLE, MENTAL, LOSS_OF_WEALTH, DANGER);
        good(JUPITER, MERCURY, "56.29", "with a malefic but aspected by a benefic (start)",
                x -> x.withMalefic() && x.aspectedByBenefic(), START, WEALTH, VEHICLES);
        bad(JUPITER, MERCURY, "56.29", "with a malefic but aspected by a benefic (end)",
                x -> x.withMalefic() && x.aspectedByBenefic(), END, LOSS_OF_WEALTH, ILLNESS);
        bad(JUPITER, MERCURY, "56.30-31", "lord of the 2nd or 7th", x -> x.lordOf(2, 7), WHOLE, DANGER);

        good(JUPITER, KETU, "56.32", "with or aspected by a benefic", Ctx::withOrAspectedByBenefic, WHOLE, WEALTH);
        bad(JUPITER, KETU, "56.33-34", "6th, 8th or 12th from the dasha lord, or with malefics",
                x -> x.fromDasha(6, 8, 12) || x.withMalefic(), WHOLE,
                LOSS_OF_POSITION, CONFINEMENT, ILLNESS, KINSMEN, MENTAL);
        good(JUPITER, KETU, "56.35-36", "in the 4th, 5th, 9th or 10th from the dasha lord",
                x -> x.fromDasha(4, 5, 9, 10), WHOLE, VEHICLES, POSITION, WEALTH);
        bad(JUPITER, KETU, "56.37-38", "in the 2nd or 7th", x -> x.in(2, 7), WHOLE, ILLNESS);

        good(JUPITER, VENUS, "56.39-43", "in a kendra, trikona or the 11th, or in its own sign aspected by a benefic",
                x -> x.kendra() || x.trikona() || x.in(11) || (x.own() && x.aspectedByBenefic()), WHOLE,
                VEHICLES, WEALTH, FAMILY, PARENTS, FORTUNE);
        bad(JUPITER, VENUS, "56.44", "6th, 8th or 12th from the dasha lord or the lagna, or debilitated",
                x -> x.fromDasha(6, 8, 12) || x.in(6, 8, 12) || x.debilitated(), WHOLE, QUARRELS, SEPARATION);
        bad(JUPITER, VENUS, "56.44", "with Saturn or Rahu", x -> x.with(SATURN) || x.with(RAHU), WHOLE,
                QUARRELS, LOSS_OF_POSITION, WIFE, LOSS_OF_WEALTH);
        good(JUPITER, VENUS, "56.45-47", "in a kendra, trikona or the 2nd from the dasha lord",
                x -> x.fromDasha(1, 4, 7, 10, 5, 9, 2), WHOLE, WEALTH, WIFE, POSITION, CHILDREN, VEHICLES, LEARNING);
        bad(JUPITER, VENUS, "56.48-50", "lord of the 2nd or 7th", x -> x.lordOf(2, 7), WHOLE,
                LOSS_OF_WEALTH, DANGER, WIFE);

        good(JUPITER, SUN, "56.51-53", "exalted, in its own sign, or strong in a kendra, trikona, the 3rd, 11th or 2nd",
                x -> x.exalted() || x.own() || (x.in(1, 4, 7, 10, 5, 9, 3, 11, 2) && x.strong()), WHOLE,
                WEALTH, VEHICLES, CHILDREN, POSITION);
        bad(JUPITER, SUN, "56.54-55", "in the 6th, 8th or 12th from the lagna or the dasha lord",
                x -> x.in(6, 8, 12) || x.fromDasha(6, 8, 12), WHOLE, ILLNESS, QUARRELS, MENTAL);
        bad(JUPITER, SUN, "56.56-57", "lord of the 2nd or 7th", x -> x.lordOf(2, 7), WHOLE, ILLNESS);

        good(JUPITER, MOON, "56.58-60", "in a kendra, trikona or the 11th, or exalted or in its own sign, and full",
                x -> (x.kendra() || x.trikona() || x.in(11) || x.exalted() || x.own()) && x.full(), WHOLE,
                POSITION, WIFE, CHILDREN, FORTUNE);
        bad(JUPITER, MOON, "56.61-63", "weak, with malefics, or in the 6th, 8th or 12th from the lagna or the dasha lord",
                x -> x.weak() || x.withMalefic() || x.in(6, 8, 12) || x.fromDasha(6, 8, 12), WHOLE,
                LOSS_OF_WEALTH, ABROAD, LOSS_OF_POSITION, QUARRELS, PARENTS);
        bad(JUPITER, MOON, "56.64", "lord of the 2nd or 7th", x -> x.lordOf(2, 7), WHOLE, ILLNESS);

        good(JUPITER, MARS, "56.65-66", "exalted or in its own sign, in the rasi or the navamsa",
                x -> x.exalted() || x.own() || x.ownOrExaltedNavamsa(), WHOLE, WIFE, LAND, COURAGE, POSITION);
        good(JUPITER, MARS, "56.67-68", "in a kendra, trikona, the 11th or 2nd, with or aspected by benefics",
                x -> x.in(1, 4, 7, 10, 5, 9, 11, 2) && x.withOrAspectedByBenefic(), WHOLE,
                WEALTH, WIFE, CHILDREN, POSITION);
        bad(JUPITER, MARS, "56.69-71", "8th or 12th from the dasha lord, or debilitated, with or aspected by malefics",
                x -> x.fromDasha(8, 12) || (x.debilitated() && x.withOrAspectedByMalefic()), START,
                LOSS_OF_WEALTH, LOSS_OF_LAND, ILLNESS);
        bad(JUPITER, MARS, "56.71", "lord of the 2nd or 7th", x -> x.lordOf(2, 7), WHOLE, ILLNESS, MENTAL);

        good(JUPITER, RAHU, "56.72-75", "exalted, own sign, a kendra or trikona, or aspected by a kendra lord or a benefic",
                x -> x.exalted() || x.own() || x.kendra() || x.trikona() || x.aspectedByKendraLord()
                        || x.withOrAspectedByBenefic(), START, WEALTH, POSITION, FAMILY, ABROAD, FORTUNE);
        bad(JUPITER, RAHU, "56.76-78", "with a malefic, or 8th or 12th from the dasha lord",
                x -> x.withMalefic() || x.fromDasha(8, 12), WHOLE, DANGER, QUARRELS, ILLNESS, MENTAL);
        bad(JUPITER, RAHU, "56.79-80", "in the 2nd or 7th", x -> x.in(2, 7), WHOLE, ILLNESS);

        // ---- Chapter 57: antardashas in Saturn's dasha ----
        good(SATURN, SATURN, "57.1-3", "in its own sign, exalted, a kendra or trikona, or a yogakaraka",
                x -> x.own() || x.exalted() || x.kendra() || x.trikona() || x.yogakaraka(x.ad), WHOLE,
                POSITION, WIFE, CHILDREN, VEHICLES, LAND);
        bad(SATURN, SATURN, "57.4-5", "in the 8th or 12th, or debilitated with malefics (start)",
                x -> x.in(8, 12) || (x.debilitated() && x.withMalefic()), START, LOSS_OF_POSITION, DANGER, ILLNESS);
        bad(SATURN, SATURN, "57.4-5", "in the 8th or 12th, or debilitated with malefics (middle)",
                x -> x.in(8, 12) || (x.debilitated() && x.withMalefic()), MIDDLE, ABROAD, MENTAL);
        bad(SATURN, SATURN, "57.6-7", "lord of the 2nd or 7th", x -> x.lordOf(2, 7), WHOLE, DANGER);

        good(SATURN, MERCURY, "57.8-11", "in a kendra or trikona", x -> x.kendra() || x.trikona(), WHOLE,
                POSITION, WEALTH, VEHICLES, FORTUNE, HEALTH, FAMILY);
        good(SATURN, MERCURY, "57.12-13", "6th, 8th or 12th from the lagna or dasha lord, or with the Sun, Mars and Rahu (start)",
                Ctx::mercuryInSaturn, START, POSITION, WEALTH);
        bad(SATURN, MERCURY, "57.12-13", "6th, 8th or 12th from the lagna or dasha lord, or with the Sun, Mars and Rahu (later)",
                Ctx::mercuryInSaturn, MIDDLE_END, ILLNESS, LOSS_OF_POSITION, MENTAL);
        bad(SATURN, MERCURY, "57.14-15", "lord of the 2nd or 7th", x -> x.lordOf(2, 7), WHOLE, ILLNESS);

        bad(SATURN, KETU, "57.16-18", "however placed", x -> true, WHOLE,
                LOSS_OF_POSITION, DANGER, LOSS_OF_WEALTH, ABROAD);
        good(SATURN, KETU, "57.16-18", "related to the lagna lord (start)", x -> x.related(x.lagnaLord()), START,
                WEALTH, FORTUNE);
        good(SATURN, KETU, "57.19", "in a kendra, trikona, the 3rd or 11th from the dasha lord",
                x -> x.fromDasha(1, 4, 7, 10, 5, 9, 3, 11), WHOLE, HEALTH, COURAGE, FORTUNE, POSITION);
        bad(SATURN, KETU, "57.20-21", "in the 8th or 12th from the lagna or the dasha lord",
                x -> x.in(8, 12) || x.fromDasha(8, 12), WHOLE, DANGER, ILLNESS, SEPARATION);
        bad(SATURN, KETU, "57.22-23", "in the 2nd or 7th", x -> x.in(2, 7), WHOLE, ILLNESS);

        good(SATURN, VENUS, "57.24-27", "in a kendra, trikona or the 11th, with or aspected by benefics",
                x -> (x.kendra() || x.trikona() || x.in(11)) && x.withOrAspectedByBenefic(), WHOLE,
                WIFE, CHILDREN, WEALTH, HEALTH, FAMILY, POSITION, VEHICLES);
        bad(SATURN, VENUS, "57.28-29", "debilitated, combust, or in the 6th, 8th or 12th",
                x -> x.debilitated() || x.combust() || x.in(6, 8, 12), WHOLE, WIFE, LOSS_OF_POSITION, MENTAL, QUARRELS);
        good(SATURN, VENUS, "57.30-31", "in the 9th, 11th or a kendra from the dasha lord",
                x -> x.fromDasha(9, 11, 1, 4, 7, 10), WHOLE, POSITION, FORTUNE, LEARNING, WIFE, CHILDREN);
        bad(SATURN, VENUS, "57.32-34", "6th, 8th or 12th from the dasha lord", x -> x.fromDasha(6, 8, 12), WHOLE,
                ILLNESS, QUARRELS);
        bad(SATURN, VENUS, "57.35-36", "lord of the 2nd or 7th", x -> x.lordOf(2, 7), WHOLE, ILLNESS);

        good(SATURN, SUN, "57.37-38", "exalted, own sign, with the 9th lord, or in a kendra or trikona with or aspected by benefics",
                x -> x.exalted() || x.own() || x.withLordOf(9)
                        || ((x.kendra() || x.trikona()) && x.withOrAspectedByBenefic()), WHOLE,
                POSITION, FAMILY, CHILDREN, VEHICLES);
        bad(SATURN, SUN, "57.39-41", "in the 8th or 12th from the lagna or the dasha lord",
                x -> x.in(8, 12) || x.fromDasha(8, 12), WHOLE, ILLNESS, LOSS_OF_POSITION, MENTAL, KINSMEN);
        bad(SATURN, SUN, "57.42", "lord of the 2nd or 7th", x -> x.lordOf(2, 7), WHOLE, ILLNESS);

        good(SATURN, MOON, "57.43-45", "full, exalted, own sign, kendra, trikona or 11th from the dasha lord, or aspected by benefics",
                x -> x.full() || x.exalted() || x.own() || x.fromDasha(1, 4, 7, 10, 5, 9, 11) || x.aspectedByBenefic(), WHOLE,
                VEHICLES, WEALTH, FORTUNE, KINSMEN, PARENTS);
        bad(SATURN, MOON, "57.46-48", "waning, with or aspected by malefics, debilitated, or in a malefic's sign or navamsa",
                x -> x.waning() || x.withOrAspectedByMalefic() || x.debilitated() || x.inMaleficSign()
                        || x.maleficNavamsa(), MIDDLE_END, MENTAL, PARENTS, CHILDREN, LOSS_OF_WEALTH, ILLNESS);
        good(SATURN, MOON, "57.46-48", "even so, some gain at the start",
                x -> x.waning() || x.withOrAspectedByMalefic() || x.debilitated() || x.inMaleficSign()
                        || x.maleficNavamsa(), START, WEALTH);
        good(SATURN, MOON, "57.49-50", "in a kendra, trikona or the 11th from the dasha lord",
                x -> x.fromDasha(1, 4, 7, 10, 5, 9, 11), WHOLE, VEHICLES, KINSMEN, PARENTS, WIFE, POSITION);
        bad(SATURN, MOON, "57.51-52", "weak and 6th, 8th or 12th from the dasha lord",
                x -> x.weak() && x.fromDasha(6, 8, 12), WHOLE, LOSS_OF_POSITION, QUARRELS);
        bad(SATURN, MOON, "57.53-54", "lord of the 2nd or 7th", x -> x.lordOf(2, 7), WHOLE, ILLNESS);

        good(SATURN, MARS, "57.55-57", "exalted, own sign, or with the lagna lord or the dasha lord",
                x -> x.exalted() || x.own() || x.withLagnaLord() || x.withDashaLord(), WHOLE,
                WEALTH, POSITION, VEHICLES, LAND, KINSMEN);
        bad(SATURN, MARS, "57.58-60", "debilitated, combust, or in the 8th or 12th with or aspected by malefics",
                x -> x.debilitated() || x.combust() || (x.in(8, 12) && x.withOrAspectedByMalefic()), WHOLE,
                LOSS_OF_WEALTH, DANGER, ILLNESS, KINSMEN, ABROAD, EXPENSE);
        bad(SATURN, MARS, "57.61-62", "in the 2nd, or lord of the 7th or 8th", x -> x.in(2) || x.lordOf(7, 8), WHOLE,
                DANGER, ILLNESS);

        bad(SATURN, RAHU, "57.63-64", "not exalted or otherwise well placed", x -> !x.rahuWellPlacedInSaturn(), WHOLE,
                QUARRELS, MENTAL, ILLNESS, CHILDREN, EXPENSE, LOSS_OF_POSITION, ABROAD, LOSS_OF_LAND);
        good(SATURN, RAHU, "57.65-67", "with the lagna lord or a yogakaraka, exalted, own sign, or kendra or 11th from the lagna or dasha lord (start)",
                Ctx::rahuWellPlacedInSaturn, START, WEALTH, LAND, FORTUNE, FAMILY);
        good(SATURN, RAHU, "57.65-67", "the same (middle)", Ctx::rahuWellPlacedInSaturn, MIDDLE, POSITION, FRIENDS);
        good(SATURN, RAHU, "57.68", "in Aries, Virgo, Cancer, Taurus, Pisces or Sagittarius",
                x -> x.sign(Rashi.ARIES, Rashi.VIRGO, Rashi.CANCER, Rashi.TAURUS, Rashi.PISCES, Rashi.SAGITTARIUS), WHOLE,
                POSITION, WEALTH);
        bad(SATURN, RAHU, "57.69-70", "with the lord of the 2nd or 7th", x -> x.withLordOf(2, 7), WHOLE, ILLNESS);

        good(SATURN, JUPITER, "57.71-73", "in a kendra or trikona, with the lagna lord, own sign or exalted",
                x -> x.kendra() || x.trikona() || x.withLagnaLord() || x.own() || x.exalted(), WHOLE,
                POSITION, FAMILY, VEHICLES, FORTUNE, LEARNING, WIFE, CHILDREN);
        // Santhanam reads the 6th, 8th or 12th; the second translation the 6th, 3rd or 12th [VARIANT]
        bad(SATURN, JUPITER, "57.74-75", "debilitated, with malefics, or in the 6th, 8th or 12th",
                x -> x.debilitated() || x.withMalefic() || x.in(6, 8, 12), WHOLE,
                DANGER, LOSS_OF_WEALTH, LOSS_OF_POSITION, ABROAD, ILLNESS);
        good(SATURN, JUPITER, "57.76-78", "in the 5th, 9th, 11th, 2nd or a kendra from the dasha lord",
                x -> x.fromDasha(5, 9, 11, 2, 1, 4, 7, 10), WHOLE, POSITION, WIFE, FORTUNE, LEARNING, WEALTH);
        bad(SATURN, JUPITER, "57.79-80", "weak and 6th, 8th or 12th from the dasha lord",
                x -> x.weak() && x.fromDasha(6, 8, 12), WHOLE,
                QUARRELS, MENTAL, LOSS_OF_POSITION, LOSS_OF_WEALTH, CONFINEMENT, SEPARATION);
        bad(SATURN, JUPITER, "57.81-82", "lord of the 2nd or 7th", x -> x.lordOf(2, 7), WHOLE, DANGER, ILLNESS);
    }

    /** The birth chart seen from one antardasha lord, in a given dasha. */
    static final class Ctx {
        final Parashari p;
        final NatalReading nr;
        final Chart c;
        final Graha md, ad;
        /** False to read the chart as if no graha were exalted or in its own sign or moolatrikona. */
        private final boolean countsDignity;

        Ctx(Parashari p, NatalReading nr, Graha md, Graha ad) {
            this(p, nr, md, ad, true);
        }

        private Ctx(Parashari p, NatalReading nr, Graha md, Graha ad, boolean countsDignity) {
            this.p = p;
            this.nr = nr;
            this.c = nr.chart();
            this.md = md;
            this.ad = ad;
            this.countsDignity = countsDignity;
        }

        /** The same antardasha, read without dignity, to find the verses that hold on dignity alone. */
        Ctx withoutDignity() {
            return new Ctx(p, nr, md, ad, false);
        }

        private static boolean has(int[] set, int x) {
            for (int s : set) if (s == x) return true;
            return false;
        }

        private Rashi sign(Graha g) {
            return c.position(g).rashi();
        }

        /** In one of these houses from the lagna. */
        boolean in(int... houses) {
            return has(houses, c.houseOf(ad));
        }

        boolean kendra() {
            return in(1, 4, 7, 10);
        }

        boolean trikona() {
            return in(1, 5, 9);
        }

        /** In one of these places counted from the dasha lord's sign (1 = the same sign). */
        boolean fromDasha(int... places) {
            return has(places, sign(md).countTo(sign(ad)));
        }

        private Dignity dignity() {
            Dignity d = p.dignity().dignity(c, ad);
            return d == null ? Dignity.NEUTRAL : d;
        }

        boolean exalted() {
            return countsDignity && dignity() == Dignity.EXALTED;
        }

        boolean own() {
            return countsDignity && (dignity() == Dignity.OWN_SIGN || dignity() == Dignity.MOOLATRIKONA);
        }

        boolean debilitated() {
            return dignity() == Dignity.DEBILITATED;
        }

        boolean enemySign() {
            return dignity() == Dignity.ENEMY || dignity() == Dignity.GREAT_ENEMY;
        }

        boolean combust() {
            return p.afflictions().afflictions(c, ad).combustion().combust();
        }

        boolean vargottama() {
            return nr.navamsa().sign(ad) == sign(ad);
        }

        boolean strong() {
            return exalted() || own() || vargottama();
        }

        boolean weak() {
            return debilitated() || combust() || enemySign() || (ad == MOON && !p.nature().isBenefic(c, MOON));
        }

        private double moonFromSun() {
            return c.position(SUN).longitude().arcTo(c.position(MOON).longitude());
        }

        boolean waning() {
            return moonFromSun() > 180;
        }

        boolean full() {
            return Math.abs(moonFromSun() - 180) <= 60;
        }

        boolean debilitatedNavamsa() {
            return nr.navamsa().sign(ad) == DignityRules.exaltation(ad, p.conventions()).debilitationSign();
        }

        boolean ownOrExaltedNavamsa() {
            if (!countsDignity) return false;
            Rashi n = nr.navamsa().sign(ad);
            return n.lord() == ad || n == DignityRules.exaltation(ad, p.conventions()).sign();
        }

        boolean maleficNavamsa() {
            return !p.nature().isBenefic(c, nr.navamsa().sign(ad).lord());
        }

        boolean inMaleficSign() {
            return !p.nature().isBenefic(c, sign(ad).lord());
        }

        boolean sign(Rashi... signs) {
            return Arrays.asList(signs).contains(sign(ad));
        }

        /** Conjunct: in the same sign. */
        boolean with(Graha g) {
            return g != ad && sign(g) == sign(ad);
        }

        Graha lagnaLord() {
            return c.lagnaRashi().lord();
        }

        boolean withLagnaLord() {
            return with(lagnaLord());
        }

        boolean withDashaLord() {
            return with(md);
        }

        /** With a planet that owns one of these houses. */
        boolean withLordOf(int... houses) {
            for (Graha g : Graha.values()) {
                if (!with(g)) continue;
                for (int h : c.housesOwnedBy(g)) if (has(houses, h)) return true;
            }
            return false;
        }

        boolean lordOf(int... houses) {
            for (int h : c.housesOwnedBy(ad)) if (has(houses, h)) return true;
            return false;
        }

        /** {@code g} casts a full aspect on the antardasha lord. */
        boolean aspectedBy(Graha g) {
            if (g == ad) return false;
            int d = sign(g).countTo(sign(ad));
            return d > 1 && AspectRules.strength(g, d, p.conventions()) >= 1;
        }

        private boolean aspects(Graha g) {
            if (g == ad) return false;
            int d = sign(ad).countTo(sign(g));
            return d > 1 && AspectRules.strength(ad, d, p.conventions()) >= 1;
        }

        /** Conjunct with {@code g}, or either fully aspects the other. */
        boolean related(Graha g) {
            return with(g) || aspectedBy(g) || aspects(g);
        }

        private boolean benefic(Graha g) {
            return p.nature().isBenefic(c, g);
        }

        boolean withMalefic() {
            for (Graha g : Graha.values()) if (with(g) && !benefic(g)) return true;
            return false;
        }

        boolean aspectedByBenefic() {
            for (Graha g : Graha.values()) if (aspectedBy(g) && benefic(g)) return true;
            return false;
        }

        boolean withOrAspectedByBenefic() {
            for (Graha g : Graha.values()) if ((with(g) || aspectedBy(g)) && benefic(g)) return true;
            return false;
        }

        boolean withOrAspectedByMalefic() {
            for (Graha g : Graha.values()) if ((with(g) || aspectedBy(g)) && !benefic(g)) return true;
            return false;
        }

        boolean aspectedByKendraLord() {
            for (Graha g : Graha.values()) {
                if (!aspectedBy(g)) continue;
                for (int h : c.housesOwnedBy(g)) if (h == 1 || h == 4 || h == 7 || h == 10) return true;
            }
            return false;
        }

        boolean yogakaraka(Graha g) {
            return !g.isNode() && p.lordship().lordship(c, g).has(Lordship.Role.YOGAKARAKA);
        }

        private boolean withYogakaraka() {
            for (Graha g : Graha.values()) if (with(g) && yogakaraka(g)) return true;
            return false;
        }

        /** 57.12-13: Mercury 6th, 8th or 12th from the lagna or Saturn, or with the Sun, Mars and Rahu together. */
        boolean mercuryInSaturn() {
            return in(6, 8, 12) || fromDasha(6, 8, 12) || (with(SUN) && with(MARS) && with(RAHU));
        }

        /** 57.65-67: Rahu with the lagna lord or a yogakaraka, exalted, own sign, or kendra or 11th from the lagna or Saturn. */
        boolean rahuWellPlacedInSaturn() {
            return withLagnaLord() || withYogakaraka() || exalted() || own() || in(1, 4, 7, 10, 11)
                    || fromDasha(1, 4, 7, 10, 11);
        }
    }
}
