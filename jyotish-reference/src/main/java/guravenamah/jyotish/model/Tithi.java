package guravenamah.jyotish.model;

/**
 * The thirty tithis of a lunar month: each is 12° of the Moon's motion away from the Sun. Fifteen are waxing (shukla) and
 * end with the full moon, fifteen are waning (krishna) and end with the new moon (confirmed/tithi-pravesh.md).
 */
public enum Tithi {
    SHUKLA_PRATIPADA, SHUKLA_DVITIYA, SHUKLA_TRITIYA, SHUKLA_CHATURTHI,
    SHUKLA_PANCHAMI, SHUKLA_SHASHTHI, SHUKLA_SAPTAMI, SHUKLA_ASHTAMI,
    SHUKLA_NAVAMI, SHUKLA_DASHAMI, SHUKLA_EKADASHI, SHUKLA_DVADASHI,
    SHUKLA_TRAYODASHI, SHUKLA_CHATURDASHI, PURNIMA,
    KRISHNA_PRATIPADA, KRISHNA_DVITIYA, KRISHNA_TRITIYA, KRISHNA_CHATURTHI,
    KRISHNA_PANCHAMI, KRISHNA_SHASHTHI, KRISHNA_SAPTAMI, KRISHNA_ASHTAMI,
    KRISHNA_NAVAMI, KRISHNA_DASHAMI, KRISHNA_EKADASHI, KRISHNA_DVADASHI,
    KRISHNA_TRAYODASHI, KRISHNA_CHATURDASHI, AMAVASYA;

    /** Degrees of Moon minus Sun in one tithi. */
    public static final double SPAN = 12;

    /** The tithi running when the Sun and Moon are at these longitudes. */
    public static Tithi of(Longitude sun, Longitude moon) {
        return values()[(int) (sun.arcTo(moon) / SPAN) % values().length];
    }

    /** 1 for the first after the new moon to 30, which ends at the next. */
    public int number() {
        return ordinal() + 1;
    }

    /** "Krishna Tritiya". */
    public String displayName() {
        return Names.display(this);
    }
}
