package guravenamah.jyotish.model;

/**
 * The eleven karanas. A karana is half a tithi, so a lunar month has 60: the first half of its first tithi is Kimstughna,
 * then the seven movable ones, Bava to Vishti, run eight times over, and Shakuni, Chatushpada and Naga end the month.
 */
public enum Karana {
    BAVA, BALAVA, KAULAVA, TAITILA, GARAJA, VANIJA, VISHTI, SHAKUNI, CHATUSHPADA, NAGA, KIMSTUGHNA;

    /** Degrees of Moon minus Sun in one karana. */
    public static final double SPAN = Tithi.SPAN / 2;
    private static final int MOVABLE = 7, IN_MONTH = 60;

    /** The karana running when the Sun and Moon are at these longitudes. */
    public static Karana of(Longitude sun, Longitude moon) {
        int half = (int) (sun.arcTo(moon) / SPAN) % IN_MONTH;   // 0 for the first half of the first tithi
        if (half == 0) return KIMSTUGHNA;
        return half <= 8 * MOVABLE ? values()[(half - 1) % MOVABLE] : values()[MOVABLE + half - 8 * MOVABLE - 1];
    }

    /** "Bava". */
    public String displayName() {
        return Names.display(this);
    }
}
