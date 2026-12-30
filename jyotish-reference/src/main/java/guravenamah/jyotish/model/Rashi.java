package guravenamah.jyotish.model;

import java.util.List;

/** The twelve signs. {@link #number()} is 1 for Aries, as in the rulebook's code conventions. */
public enum Rashi {
    ARIES("Mesha", Graha.MARS),
    TAURUS("Vrishabha", Graha.VENUS, Graha.MOON),
    GEMINI("Mithuna", Graha.MERCURY),
    CANCER("Karka", Graha.MOON),
    LEO("Simha", Graha.SUN),
    VIRGO("Kanya", Graha.MERCURY, Graha.RAHU),
    LIBRA("Tula", Graha.VENUS),
    SCORPIO("Vrishchika", Graha.MARS, Graha.KETU),
    SAGITTARIUS("Dhanu", Graha.JUPITER),
    CAPRICORN("Makara", Graha.SATURN),
    AQUARIUS("Kumbha", Graha.SATURN, Graha.RAHU),
    PISCES("Meena", Graha.JUPITER);

    public enum Modality { MOVABLE, FIXED, DUAL }

    private final String sanskrit;
    private final Graha lord;
    private final List<Graha> lords;

    Rashi(String sanskrit, Graha lord) {
        this.sanskrit = sanskrit;
        this.lord = lord;
        this.lords = List.of(lord);
    }

    /** A sign with a co-lord: the Moon for Taurus, Rahu for Aquarius and Virgo, Ketu for Scorpio (confirmed/lordship.md). */
    Rashi(String sanskrit, Graha lord, Graha coLord) {
        this.sanskrit = sanskrit;
        this.lord = lord;
        this.lords = List.of(lord, coLord);
    }

    /** "Aries". */
    public String western() {
        return Names.display(this);
    }

    public String sanskrit() {
        return sanskrit;
    }

    /** The primary lord: the dispositor of a graha in this sign, and the lord for friendship and dignity. */
    public Graha lord() {
        return lord;
    }

    /** Every lord of this sign, primary first: Saturn and Rahu for Aquarius, Mars and Ketu for Scorpio. */
    public List<Graha> lords() {
        return lords;
    }

    public int number() {
        return ordinal() + 1;
    }

    /** Its symbol, nature, weaknesses, what it signifies, and its rules and remedies, as Rath describes them (confirmed/rashi-nature.md). */
    public RashiNature nature() {
        return RashiNature.of(this);
    }

    public Modality modality() {
        return Modality.values()[ordinal() % 3];
    }

    /**
     * The badhaka (obstructing) sign for a lagna in this sign, or for any house that falls in it: the 11th from a movable
     * sign, the 9th from a fixed one, the 7th from a dual one (confirmed/badhaka.md). Its dispositor is {@link #lord()}.
     */
    public Rashi badhaka() {
        return plus(switch (modality()) {
            case MOVABLE -> 11;
            case FIXED -> 9;
            case DUAL -> 7;
        });
    }

    /** Fire for Aries, then earth, air and water in turn. */
    public Tattva element() {
        return switch (ordinal() % 4) {
            case 0 -> Tattva.AGNI;
            case 1 -> Tattva.PRITHVI;
            case 2 -> Tattva.VAYU;
            default -> Tattva.JALA;
        };
    }

    /**
     * The signs this one aspects, rashi drishti (confirmed/rashi-drishti.md): a movable sign the fixed ones and a fixed sign the
     * movable ones, except the one next to it, and a dual sign the other dual ones.
     */
    public List<Rashi> aspects() {
        return (switch (modality()) {
            case MOVABLE -> List.of(5, 8, 11);
            case FIXED -> List.of(3, 6, 9);
            case DUAL -> List.of(4, 7, 10);
        }).stream().map(this::plus).toList();
    }

    public boolean isOdd() {
        return ordinal() % 2 == 0;
    }

    /** The sign {@code n} places on, counted inclusively: plus(1) is this sign, plus(7) the opposite. */
    public Rashi plus(int n) {
        return values()[Math.floorMod(ordinal() + n - 1, 12)];
    }

    /** Inclusive count from this sign to {@code other}: 1 if equal, 7 if opposite. */
    public int countTo(Rashi other) {
        return Math.floorMod(other.ordinal() - ordinal(), 12) + 1;
    }

    public static Rashi ofNumber(int number) {
        return values()[Math.floorMod(number - 1, 12)];
    }
}
