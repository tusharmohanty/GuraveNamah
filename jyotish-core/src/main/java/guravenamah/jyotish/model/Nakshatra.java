package guravenamah.jyotish.model;

/** The 27 nakshatras with their Vimshottari lords. {@link #number()} is 1 for Ashwini. */
public enum Nakshatra {
    ASHWINI, BHARANI, KRITTIKA, ROHINI, MRIGASHIRA, ARDRA, PUNARVASU, PUSHYA, ASHLESHA,
    MAGHA, PURVA_PHALGUNI, UTTARA_PHALGUNI, HASTA, CHITRA, SWATI, VISHAKHA, ANURADHA, JYESHTHA,
    MULA, PURVA_ASHADHA, UTTARA_ASHADHA, SHRAVANA, DHANISHTA, SHATABHISHA, PURVA_BHADRAPADA,
    UTTARA_BHADRAPADA, REVATI;

    /** 13°20'. */
    public static final double SPAN = 360.0 / 27.0;

    private static final Graha[] LORDS = {Graha.KETU, Graha.VENUS, Graha.SUN, Graha.MOON, Graha.MARS,
            Graha.RAHU, Graha.JUPITER, Graha.SATURN, Graha.MERCURY};

    public int number() {
        return ordinal() + 1;
    }

    public Graha lord() {
        return LORDS[ordinal() % 9];
    }

    public double start() {
        return ordinal() * SPAN;
    }
}
