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
 * @param kartariNature     which benefic/malefic test kartari uses, natural or functional by lagna
 */
public record Conventions(boolean trueNode, NodeAspects nodeAspects, NodeExaltation nodeExaltation,
                          BrightMoon brightMoon, boolean strictPapaKartari, double grahanaOrb,
                          KartariNature kartariNature) {

    public static final double GRAHANA_SAME_SIGN = 0;

    /**
     * Rahu and Ketu aspects. {@link #NONE}: BPHS ch. 26 gives the nodes no aspects [Classical].
     * {@link #SEVENTH_ONLY}: one full aspect on the opposite house [Commentary].
     * {@link #FIFTH_SEVENTH_NINTH}: full aspects like Jupiter's, later practice with no BPHS verse [Commentary];
     * project default (Tushar, 2026-12-04).
     */
    public enum NodeAspects { NONE, SEVENTH_ONLY, FIFTH_SEVENTH_NINTH }

    /**
     * Rahu's and Ketu's exaltation (debilitation in the opposite sign).
     * {@link #TAURUS_SCORPIO}: BPHS 47.34-39 and SC 16.1 [Classical]; no moolatrikona for the nodes.
     * {@link #GEMINI_SCORPIO}: Rahu exalted in Gemini (Rath), Ketu in Scorpio (BPHS, SC); moolatrikonas Virgo and
     * Pisces (Rath). Project default (Tushar, 2026-12-06; confirmed/node-dignities.md).
     */
    public enum NodeExaltation { TAURUS_SCORPIO, GEMINI_SCORPIO }

    /**
     * When the Moon counts as a natural benefic. Elongation e = Moon minus Sun, 0..360°.
     * <ul>
     *   <li>{@link #SHUKLA_PAKSHA}: waxing, 0 &lt; e &lt; 180. BPHS 3.10-11 ("decreasing Moon" is malefic) [Classical].</li>
     *   <li>{@link #ASHTAMI_TO_ASHTAMI}: Shukla Ashtami to Krishna Ashtami, 90 &le; e &le; 270, i.e. at least half lit.
     *       Common practice [Commentary] [CHECK: no verse located yet].</li>
     *   <li>{@link #MORE_THAN_72_DEG_FROM_SUN}: more than 72° from the Sun either side (past the 6th tithi of
     *       either paksha) [Commentary] [CHECK: no verse located yet]. Project default (Tushar, 2026-12-04).</li>
     * </ul>
     * Santhanam's note to 3.10-11 also gives the Yavana view (Saravali): 0-120 medium, 120-240 very strong,
     * 240-360 weak. That grades strength, which paksha bala already measures, so it is not a switch here.
     */
    public enum BrightMoon { SHUKLA_PAKSHA, ASHTAMI_TO_ASHTAMI, MORE_THAN_72_DEG_FROM_SUN }

    /**
     * The benefic/malefic test inside kartari (who hems a house or planet in).
     * {@link #NATURAL}: BPHS 80.42 and the kartari verses name papa and shubha grahas, the natural division of
     * BPHS 3.10-11 (Moon by {@link BrightMoon}, Mercury by association) [Classical]; project default.
     * {@link #FUNCTIONAL}: judge each hemming planet by its functional nature for the lagna (BPHS ch. 34), so a
     * yogakaraka Saturn does not form papa kartari and a 3rd/6th lord Jupiter does not form shubha kartari.
     * Neutral or mixed lords and the nodes keep their natural nature. Later practice, no verse [Commentary].
     * Under either setting a yogakaraka counts as a benefic (Tushar, 2026-12-04).
     */
    public enum KartariNature { NATURAL, FUNCTIONAL }

    /**
     * Mean node, Rahu/Ketu 5-7-9 aspects and the 72° bright Moon rule (decided by Tushar 2026-12-04); Rahu exalted in
     * Gemini, Ketu in Scorpio, moolatrikonas Virgo and Pisces (2026-12-06); other values are the rulebook's current
     * defaults.
     */
    public static final Conventions PROJECT = new Conventions(false, NodeAspects.FIFTH_SEVENTH_NINTH,
            NodeExaltation.GEMINI_SCORPIO, BrightMoon.MORE_THAN_72_DEG_FROM_SUN, false, GRAHANA_SAME_SIGN,
            KartariNature.NATURAL);

    public Conventions withBrightMoon(BrightMoon rule) {
        return new Conventions(trueNode, nodeAspects, nodeExaltation, rule, strictPapaKartari, grahanaOrb, kartariNature);
    }

    public Conventions withGrahanaOrb(double orb) {
        return new Conventions(trueNode, nodeAspects, nodeExaltation, brightMoon, strictPapaKartari, orb, kartariNature);
    }

    public Conventions withKartariNature(KartariNature rule) {
        return new Conventions(trueNode, nodeAspects, nodeExaltation, brightMoon, strictPapaKartari, grahanaOrb, rule);
    }
}
