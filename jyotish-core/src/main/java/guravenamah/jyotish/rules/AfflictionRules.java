package guravenamah.jyotish.rules;

import guravenamah.jyotish.model.Graha;

/** Tables behind the affliction checks (rulebook "Afflictions, protection and doshas"). */
public final class AfflictionRules {
    private AfflictionRules() {
    }

    /**
     * Combustion orb in degrees from Santhanam's note to BPHS 7.28-29 (Surya Siddhanta tradition);
     * NaN for the Sun, Rahu and Ketu, which are never combust. [VARIANT] Saturn is 15° in most modern tables.
     */
    public static double combustionOrb(Graha g, boolean retrograde) {
        return switch (g) {
            case MOON -> 12;
            case MARS -> retrograde ? 8 : 17;
            case MERCURY -> retrograde ? 12 : 14;
            case JUPITER -> 11;
            case VENUS -> retrograde ? 8 : 10;
            case SATURN -> 16;
            case SUN, RAHU, KETU -> Double.NaN;
        };
    }

    /**
     * Marana karaka sthana house from the lagna, Jataka Parijata 17.34-36 [CHECK: secondary source].
     * Mercury 7th ([VARIANT] 4th), Venus 6th ([VARIANT] Jaimini dictum), Ketu 4th (later addition).
     */
    public static int maranaKarakaSthana(Graha g) {
        return switch (g) {
            case SUN -> 12;
            case MOON -> 8;
            case MARS, MERCURY -> 7;
            case JUPITER -> 3;
            case VENUS -> 6;
            case SATURN -> 1;
            case RAHU -> 9;
            case KETU -> 4;
        };
    }

    /** Kendradhipati rank, BPHS 34.8-10 "ascending order": Moon 1, Mercury 2, Jupiter 3, Venus 4; 0 for others. */
    public static int kendradhipatiRank(Graha g) {
        return switch (g) {
            case MOON -> 1;
            case MERCURY -> 2;
            case JUPITER -> 3;
            case VENUS -> 4;
            default -> 0;
        };
    }
}
