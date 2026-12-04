package guravenamah.jyotish.rules;

import guravenamah.jyotish.model.Dignity;
import guravenamah.jyotish.model.Graha;

/** Fixed numbers of BPHS ch. 27 (rulebook "Shadbala", confirmed against Santhanam ch. 27). */
public final class ShadbalaRules {
    private ShadbalaRules() {
    }

    /** 27.13-14: 60 x n / 7, Saturn 1 .. Sun 7. */
    public static double naisargika(Graha g) {
        int n = switch (g) {
            case SUN -> 7; case MOON -> 6; case VENUS -> 5; case JUPITER -> 4; case MERCURY -> 3; case MARS -> 2;
            case SATURN -> 1; default -> 0;
        };
        return 60.0 * n / 7.0;
    }

    /** 27.32-33 minimum total, rupas. [VARIANT] Phaladeepika 4.22 gives the Moon 6.5. */
    public static double requiredRupas(Graha g) {
        return switch (g) {
            case SUN, JUPITER -> 6.5; case MOON -> 6; case MARS, SATURN -> 5; case MERCURY -> 7; case VENUS -> 5.5;
            default -> Double.NaN;
        };
    }

    /**
     * Saptavargaja points per varga (27.2-4). Exaltation is not in the verse's list; an exalted graha is scored by
     * its relationship with the sign lord [VARIANT: some software scores it as own sign].
     */
    public static double saptavargajaPoints(Dignity d) {
        return switch (d) {
            case MOOLATRIKONA -> 45; case OWN_SIGN -> 30; case GREAT_FRIEND -> 20; case FRIEND -> 15;
            case NEUTRAL -> 10; case ENEMY -> 4; case GREAT_ENEMY -> 2;
            case EXALTED, DEBILITATED -> throw new IllegalArgumentException("score by relationship: " + d);
        };
    }

    /** Drekkana bala part (0, 1, 2) that earns 15 virupas (27.6; male 1st, female 2nd, neuter 3rd). */
    public static int drekkanaPart(Graha g) {
        return switch (g) {
            case SUN, MARS, JUPITER -> 0;
            case MOON, VENUS -> 1;
            default -> 2;
        };
    }

    /** Weekday lords, Sunday = index 0. */
    public static final Graha[] WEEKDAY_LORDS = {Graha.SUN, Graha.MOON, Graha.MARS, Graha.MERCURY, Graha.JUPITER,
            Graha.VENUS, Graha.SATURN};

    /** Component minimums in virupas (Santhanam 27.34-36): sthana, dig, kala, chesta, ayana. */
    public static double[] componentMinimums(Graha g) {
        return switch (g) {
            case SUN, MERCURY, JUPITER -> new double[]{165, 35, 50, 112, 30};
            case MOON, VENUS -> new double[]{133, 50, 30, 100, 40};
            default -> new double[]{96, 30, 40, 67, 20};
        };
    }
}
