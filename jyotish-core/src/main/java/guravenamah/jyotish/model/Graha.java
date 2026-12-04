package guravenamah.jyotish.model;

/** The nine grahas of Parashari astrology (BPHS ch. 3). Outer planets play no part. */
public enum Graha {
    SUN("Surya", NaturalNature.MALEFIC),
    MOON("Chandra", NaturalNature.VARIABLE),
    MARS("Mangala", NaturalNature.MALEFIC),
    MERCURY("Budha", NaturalNature.VARIABLE),
    JUPITER("Guru", NaturalNature.BENEFIC),
    VENUS("Shukra", NaturalNature.BENEFIC),
    SATURN("Shani", NaturalNature.MALEFIC),
    RAHU("Rahu", NaturalNature.MALEFIC),
    KETU("Ketu", NaturalNature.MALEFIC);

    /** Moon (bright or dark) and Mercury (by association) depend on the chart. */
    public enum NaturalNature { BENEFIC, MALEFIC, VARIABLE }

    private final String sanskrit;
    private final NaturalNature nature;

    Graha(String sanskrit, NaturalNature nature) {
        this.sanskrit = sanskrit;
        this.nature = nature;
    }

    public String sanskrit() {
        return sanskrit;
    }

    public NaturalNature naturalNature() {
        return nature;
    }

    public boolean isNode() {
        return this == RAHU || this == KETU;
    }

    /** Sun to Saturn: the seven grahas that own signs and have classical dignities. */
    public static final Graha[] SEVEN = {SUN, MOON, MARS, MERCURY, JUPITER, VENUS, SATURN};
}
