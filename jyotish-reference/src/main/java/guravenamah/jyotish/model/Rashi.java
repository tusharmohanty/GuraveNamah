package guravenamah.jyotish.model;

/** The twelve signs. {@link #number()} is 1 for Aries, as in the rulebook's code conventions. */
public enum Rashi {
    ARIES("Mesha", Graha.MARS),
    TAURUS("Vrishabha", Graha.VENUS),
    GEMINI("Mithuna", Graha.MERCURY),
    CANCER("Karka", Graha.MOON),
    LEO("Simha", Graha.SUN),
    VIRGO("Kanya", Graha.MERCURY),
    LIBRA("Tula", Graha.VENUS),
    SCORPIO("Vrishchika", Graha.MARS),
    SAGITTARIUS("Dhanu", Graha.JUPITER),
    CAPRICORN("Makara", Graha.SATURN),
    AQUARIUS("Kumbha", Graha.SATURN),
    PISCES("Meena", Graha.JUPITER);

    public enum Modality { MOVABLE, FIXED, DUAL }

    public enum Element { FIRE, EARTH, AIR, WATER }

    private final String sanskrit;
    private final Graha lord;

    Rashi(String sanskrit, Graha lord) {
        this.sanskrit = sanskrit;
        this.lord = lord;
    }

    /** "Aries". */
    public String western() {
        return Names.display(this);
    }

    public String sanskrit() {
        return sanskrit;
    }

    public Graha lord() {
        return lord;
    }

    public int number() {
        return ordinal() + 1;
    }

    public Modality modality() {
        return Modality.values()[ordinal() % 3];
    }

    public Element element() {
        return Element.values()[ordinal() % 4];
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
