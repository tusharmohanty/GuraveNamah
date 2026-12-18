package guravenamah.jyotish.rules;

import guravenamah.jyotish.model.Conventions;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.Rashi;

/**
 * Exaltation, debilitation and moolatrikona data. BPHS ch. 3 vv. 49-54 for the seven grahas
 * (verified in the rulebook); Rahu/Ketu follow {@link Conventions#nodeExaltation()}.
 */
public final class DignityRules {
    private DignityRules() {
    }

    /** Exaltation sign and peak degree. */
    public record Exaltation(Rashi sign, double degree) {
        public Rashi debilitationSign() {
            return sign.plus(7);
        }
    }

    /** Moolatrikona range [from, to) within one sign. */
    public record Moolatrikona(Rashi sign, double from, double to) {
        public boolean contains(Rashi r, double deg) {
            return r == sign && deg >= from && deg < to;
        }
    }

    public static Exaltation exaltation(Graha g, Conventions c) {
        boolean classical = c.nodeExaltation() == Conventions.NodeExaltation.TAURUS_SCORPIO;
        return switch (g) {
            case SUN -> new Exaltation(Rashi.ARIES, 10);
            case MOON -> new Exaltation(Rashi.TAURUS, 3);
            case MARS -> new Exaltation(Rashi.CAPRICORN, 28);
            case MERCURY -> new Exaltation(Rashi.VIRGO, 15);
            case JUPITER -> new Exaltation(Rashi.CANCER, 5);
            case VENUS -> new Exaltation(Rashi.PISCES, 27);
            case SATURN -> new Exaltation(Rashi.LIBRA, 20);
            case RAHU -> new Exaltation(classical ? Rashi.TAURUS : Rashi.GEMINI, Double.NaN);
            case KETU -> new Exaltation(Rashi.SCORPIO, Double.NaN);              // both conventions
        };
    }

    /**
     * Moolatrikona under the given conventions. Under {@link Conventions.NodeExaltation#GEMINI_SCORPIO} Rahu's is
     * Virgo and Ketu's Pisces, each the whole sign (Rath; confirmed/node-dignities.md); the classical convention
     * gives the nodes none.
     */
    public static Moolatrikona moolatrikona(Graha g, Conventions c) {
        if (c.nodeExaltation() == Conventions.NodeExaltation.GEMINI_SCORPIO) {
            if (g == Graha.RAHU) return new Moolatrikona(Rashi.VIRGO, 0, 30);
            if (g == Graha.KETU) return new Moolatrikona(Rashi.PISCES, 0, 30);
        }
        return moolatrikona(g);
    }

    /** The seven grahas' moolatrikona (BPHS ch. 3); null for Rahu and Ketu, whose depends on the conventions. */
    public static Moolatrikona moolatrikona(Graha g) {
        return switch (g) {
            case SUN -> new Moolatrikona(Rashi.LEO, 0, 20);
            case MOON -> new Moolatrikona(Rashi.TAURUS, 3, 30);       // [VARIANT] BPHS reading
            case MARS -> new Moolatrikona(Rashi.ARIES, 0, 12);
            case MERCURY -> new Moolatrikona(Rashi.VIRGO, 15, 20);
            case JUPITER -> new Moolatrikona(Rashi.SAGITTARIUS, 0, 10);
            case VENUS -> new Moolatrikona(Rashi.LIBRA, 0, 15);       // [VARIANT] BPHS reading
            case SATURN -> new Moolatrikona(Rashi.AQUARIUS, 0, 20);
            case RAHU, KETU -> null;
        };
    }
}
