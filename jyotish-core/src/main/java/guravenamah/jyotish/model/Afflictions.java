package guravenamah.jyotish.model;

/**
 * The conditions that modify a graha beyond shadbala (rulebook "Afflictions, protection and doshas").
 */
public record Afflictions(Graha graha, Combustion combustion, Kartari kartari, MaranaKarakaSthana mks,
                          KendradhipatiDosha kendradhipati, Grahana grahana,
                          boolean retrograde) {

    /**
     * @param distance  angular distance from the Sun, 0..180°
     * @param orb       combustion orb used (Santhanam's note to BPHS 7.28-29), NaN if never combust
     * @param combust   distance within the orb
     * @param rayFactor BPHS 7.28-29 graded effectiveness: 0 at the Sun, 1 at 180°, linear between
     */
    public record Combustion(double distance, double orb, boolean combust, double rayFactor) {
    }

    /**
     * Hemming by the 12th and 2nd from the graha's house. A graha can be hemmed both ways.
     *
     * @param papa        malefics on both sides (full papa kartari)
     * @param shubha      benefics on both sides (full shubha kartari)
     * @param papaSides   how many of the two sides hold a malefic, 0..2; 1 is a partial kartari [Commentary]
     * @param shubhaSides how many of the two sides hold a benefic, 0..2
     */
    public record Kartari(boolean papa, boolean shubha, int papaSides, int shubhaSides) {
        public boolean partialPapa() {
            return papaSides == 1;
        }
    }

    /**
     * @param house       the graha's MKS house (Jataka Parijata 17.34-36), 0 if none
     * @param inMks       the graha occupies it
     * @param aggravated  in MKS and also joined or aspected by a malefic, or in an enemy or debilitation sign
     */
    public record MaranaKarakaSthana(int house, boolean inMks, boolean aggravated) {
    }

    /**
     * @param present   a natural benefic owns a kendra (4, 7, 10) without owning a trikona
     * @param severity  0 if absent; else ascending with the planet (Moon 1 .. Venus 4) and house (4th < 7th < 10th),
     *                  as planetRank * 3 + houseRank, so 4..15
     */
    public record KendradhipatiDosha(boolean present, int severity) {
    }

    /**
     * Grahana dosha: the Sun or Moon with Rahu or Ketu. Not a named BPHS dosha; it is a later-text and
     * modern-practice condition (eclipse yoga; BPHS only names eclipse births, ch. 85-86, as a separate topic)
     * [VARIANT]. Only the Sun and Moon can carry it.
     *
     * @param node     the nearer node, null if the graha is not the Sun or Moon
     * @param distance angular distance to that node, 0..180°
     * @param sameSign the node is in the same sign
     * @param present  the project's test is met ({@code Conventions.grahanaOrb})
     */
    public record Grahana(Graha node, double distance, boolean sameSign, boolean present) {
        public static final Grahana NOT_APPLICABLE = new Grahana(null, Double.NaN, false, false);
    }
}
