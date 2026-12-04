package guravenamah.jyotish.model;

/**
 * Choices BPHS leaves open, fixed per project so every calculator gives the same answer
 * (rulebook "Open questions"). {@link #PROJECT} holds the decisions made so far.
 *
 * @param trueNode         Rahu/Ketu from the true node instead of the mean node
 * @param nodeAspects      which houses Rahu and Ketu aspect
 * @param nodeExaltation   which signs Rahu and Ketu are exalted in
 * @param brightMoon       rule for when the Moon counts as a natural benefic
 * @param strictPapaKartari BPHS 80.42 reading: direct malefic in the 12th and retrograde malefic in the 2nd;
 *                          false counts any malefics in both places (common practice)
 * @param grahanaOrb        grahana dosha test for the Sun or Moon with Rahu or Ketu: 0 means same sign
 *                          (common reading); a positive value means within that many degrees, in any sign
 */
public record Conventions(boolean trueNode, NodeAspects nodeAspects, NodeExaltation nodeExaltation,
                          BrightMoon brightMoon, boolean strictPapaKartari, double grahanaOrb) {

    public static final double GRAHANA_SAME_SIGN = 0;

    public enum NodeAspects { NONE, SEVENTH_ONLY, FIFTH_SEVENTH_NINTH }

    public enum NodeExaltation { TAURUS_SCORPIO, GEMINI_SAGITTARIUS }

    public enum BrightMoon { SHUKLA_PAKSHA, MORE_THAN_72_DEG_FROM_SUN }

    /** Mean node (decided by Tushar 2026-12-04); other values are the rulebook's current defaults. */
    public static final Conventions PROJECT = new Conventions(false, NodeAspects.SEVENTH_ONLY,
            NodeExaltation.TAURUS_SCORPIO, BrightMoon.SHUKLA_PAKSHA, false, GRAHANA_SAME_SIGN);

    public Conventions withGrahanaOrb(double orb) {
        return new Conventions(trueNode, nodeAspects, nodeExaltation, brightMoon, strictPapaKartari, orb);
    }
}
