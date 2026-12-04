package guravenamah.jyotish.model;

import java.util.Map;

/**
 * Ashtakavarga of a chart (BPHS ch. 66-72). Every array has 12 entries indexed by {@link Rashi#ordinal()}.
 *
 * @param bav         bhinnashtakavarga of each of the seven grahas, 0..8 per sign
 * @param sav         sarvashtakavarga, the sum of the seven BAVs (337 in all)
 * @param trikona     each BAV after trikona shodhana (ch. 67)
 * @param reduced     each BAV after trikona and then ekadhipatya shodhana (ch. 68)
 * @param rasiPinda   sum of reduced bindus x rasi multiplier (ch. 69)
 * @param grahaPinda  sum of reduced bindus of occupied signs x the occupants' graha multipliers (ch. 69)
 */
public record Ashtakavarga(Map<Graha, int[]> bav, int[] sav, Map<Graha, int[]> trikona, Map<Graha, int[]> reduced,
                           Map<Graha, Integer> rasiPinda, Map<Graha, Integer> grahaPinda) {

    public int bav(Graha g, Rashi r) {
        return bav.get(g)[r.ordinal()];
    }

    public int sav(Rashi r) {
        return sav[r.ordinal()];
    }

    /** Shodhya pinda = rasi pinda + graha pinda. */
    public int shodhyaPinda(Graha g) {
        return rasiPinda.get(g) + grahaPinda.get(g);
    }
}
