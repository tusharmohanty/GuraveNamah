package guravenamah.jyotish.rules;

import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.Rashi;

import java.util.Map;

/**
 * Bindu tables of BPHS ch. 66 and the multipliers of ch. 69 (rulebook "Ashtakavarga"). Houses are counted
 * inclusively from each contributor (1 = its own sign). Contributor order: the seven grahas, then the lagna.
 */
public final class AshtakavargaRules {
    private AshtakavargaRules() {
    }

    /** Index of the lagna in a contributor row. */
    public static final int LAGNA = 7;

    private static final Map<Graha, int[][]> BINDUS = Map.of(
            Graha.SUN, new int[][]{
                    {1, 2, 4, 7, 8, 9, 10, 11}, {3, 6, 10, 11}, {1, 2, 4, 7, 8, 9, 10, 11}, {3, 5, 6, 9, 10, 11, 12},
                    {5, 6, 9, 11}, {6, 7, 12}, {1, 2, 4, 7, 8, 9, 10, 11}, {3, 4, 6, 10, 11, 12}},
            Graha.MOON, new int[][]{
                    {3, 6, 7, 8, 10, 11}, {1, 3, 6, 7, 10, 11}, {2, 3, 5, 6, 9, 10, 11}, {1, 3, 4, 5, 7, 8, 10, 11},
                    {1, 4, 7, 8, 10, 11, 12}, {3, 4, 5, 7, 9, 10, 11}, {3, 5, 6, 11}, {3, 6, 10, 11}},
            Graha.MARS, new int[][]{
                    {3, 5, 6, 10, 11}, {3, 6, 11}, {1, 2, 4, 7, 8, 10, 11}, {3, 5, 6, 11},
                    {6, 10, 11, 12}, {6, 8, 11, 12}, {1, 4, 7, 8, 9, 10, 11}, {1, 3, 6, 10, 11}},
            Graha.MERCURY, new int[][]{
                    {5, 6, 9, 11, 12}, {2, 4, 6, 8, 10, 11}, {1, 2, 4, 7, 8, 9, 10, 11}, {1, 3, 5, 6, 9, 10, 11, 12},
                    {6, 8, 11, 12}, {1, 2, 3, 4, 5, 8, 9, 11}, {1, 2, 4, 7, 8, 9, 10, 11}, {1, 2, 4, 6, 8, 10, 11}},
            Graha.JUPITER, new int[][]{
                    {1, 2, 3, 4, 7, 8, 9, 10, 11}, {2, 5, 7, 9, 11}, {1, 2, 4, 7, 8, 10, 11}, {1, 2, 4, 5, 6, 9, 10, 11},
                    {1, 2, 3, 4, 7, 8, 10, 11}, {2, 5, 6, 9, 10, 11}, {3, 5, 6, 12}, {1, 2, 4, 5, 6, 7, 9, 10, 11}},
            Graha.VENUS, new int[][]{
                    {8, 11, 12}, {1, 2, 3, 4, 5, 8, 9, 11, 12}, {3, 5, 6, 9, 11, 12}, {3, 5, 6, 9, 11},
                    {5, 8, 9, 10, 11}, {1, 2, 3, 4, 5, 8, 9, 10, 11}, {3, 4, 5, 8, 9, 10, 11}, {1, 2, 3, 4, 5, 8, 9, 11}},
            Graha.SATURN, new int[][]{
                    {1, 2, 4, 7, 8, 10, 11}, {3, 6, 11}, {3, 5, 6, 10, 11, 12}, {6, 8, 9, 10, 11, 12},
                    {5, 6, 11, 12}, {6, 11, 12}, {3, 5, 6, 11}, {1, 3, 4, 6, 10, 11}});

    /** Houses (1..12) from contributor {@code c} (0..6 = Sun..Saturn in {@link Graha#SEVEN} order, 7 = lagna). */
    public static int[] bindus(Graha bavOf, int contributor) {
        int[][] rows = BINDUS.get(bavOf);
        if (rows == null) throw new IllegalArgumentException("no ashtakavarga for " + bavOf);
        return rows[contributor];
    }

    /** Ch. 69 rasi multipliers: Taurus, Leo 10; Gemini, Scorpio 8; Aries, Libra 7; Virgo, Capricorn 5; rest own number. */
    public static int rasiMultiplier(Rashi r) {
        return switch (r) {
            case TAURUS, LEO -> 10;
            case GEMINI, SCORPIO -> 8;
            case ARIES, LIBRA -> 7;
            case VIRGO, CAPRICORN -> 5;
            default -> r.ordinal() + 1;   // Cancer 4, Sagittarius 9, Aquarius 11, Pisces 12
        };
    }

    /** Ch. 69 graha multipliers. */
    public static int grahaMultiplier(Graha g) {
        return switch (g) {
            case JUPITER -> 10;
            case MARS -> 8;
            case VENUS -> 7;
            case SUN, MOON, MERCURY, SATURN -> 5;
            default -> 0;
        };
    }
}
