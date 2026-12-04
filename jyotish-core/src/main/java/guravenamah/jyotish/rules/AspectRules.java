package guravenamah.jyotish.rules;

import guravenamah.jyotish.model.Conventions;
import guravenamah.jyotish.model.Graha;

/**
 * Graha drishti by house distance (BPHS ch. 26 vv. 3-4, verified in the rulebook).
 * Distance is counted inclusively: the graha's own house is 1, the opposite house 7.
 */
public final class AspectRules {
    private AspectRules() {
    }

    /** Fraction of a full aspect a graha casts on the house {@code distance} away; 0 if none. */
    public static double strength(Graha g, int distance, Conventions c) {
        if (g.isNode()) {
            return switch (c.nodeAspects()) {
                case NONE -> 0;
                case SEVENTH_ONLY -> distance == 7 ? 1 : 0;
                case FIFTH_SEVENTH_NINTH -> (distance == 5 || distance == 7 || distance == 9) ? 1 : 0;
            };
        }
        if (isSpecial(g, distance)) return 1.0;
        return switch (distance) {
            case 3, 10 -> 0.25;
            case 5, 9 -> 0.5;
            case 4, 8 -> 0.75;
            case 7 -> 1.0;
            default -> 0;
        };
    }

    /** The extra full aspects of Mars (4, 8), Jupiter (5, 9) and Saturn (3, 10). */
    public static boolean isSpecial(Graha g, int distance) {
        return switch (g) {
            case MARS -> distance == 4 || distance == 8;
            case JUPITER -> distance == 5 || distance == 9;
            case SATURN -> distance == 3 || distance == 10;
            default -> false;
        };
    }
}
