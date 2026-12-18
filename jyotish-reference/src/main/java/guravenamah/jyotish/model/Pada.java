package guravenamah.jyotish.model;

/** A quarter of a nakshatra, 3°20'. The 108 padas are also the 108 navamsas. {@code number} is 1 to 4. */
public record Pada(Nakshatra nakshatra, int number) {
    /** 3°20'. */
    public static final double SPAN = 360.0 / 108.0;

    /** In padas, about 0.00001": a position on a boundary can divide out just short of it and land in the pada before. */
    private static final double ON_BOUNDARY = 1e-9;

    public Pada {
        if (nakshatra == null) throw new IllegalArgumentException("nakshatra is required");
        if (number < 1 || number > 4) throw new IllegalArgumentException("pada must be 1 to 4: " + number);
    }

    /** The pada holding a longitude. The only place that divides the zodiac into nakshatras and padas. */
    static Pada at(double degrees) {
        return ofIndex((int) Math.floor(degrees / SPAN + ON_BOUNDARY) % 108);
    }

    private static Pada ofIndex(int index) {
        return new Pada(Nakshatra.values()[index / 4], index % 4 + 1);
    }

    /** 0 for Ashwini 1 to 107 for Revati 4. */
    private int index() {
        return nakshatra.ordinal() * 4 + number - 1;
    }

    /** Dharma, artha, kama, moksha for padas 1 to 4 of every nakshatra (confirmed/nakshatras.md). */
    public Purushartha aim() {
        return Purushartha.values()[number - 1];
    }

    /** Degrees from 0° Aries. */
    public double start() {
        return index() * SPAN;
    }

    /** The sign it lies in: nine padas to each. */
    public Rashi rashi() {
        return Rashi.values()[index() / 9];
    }

    /** The navamsa (D9) sign: the padas run through the signs from Aries, nine times over. */
    public Rashi navamsa() {
        return Rashi.values()[index() % 12];
    }

    /**
     * Vargottama: the navamsa sign is the sign the pada lies in. Twelve padas: the first of a movable sign, the fifth of
     * a fixed sign, the ninth of a dual sign (confirmed/nakshatras.md).
     */
    public boolean vargottama() {
        return navamsa() == rashi();
    }

    /** Which navamsa of its sign the pada is, 1 to 9. */
    public int numberInSign() {
        return index() % 9 + 1;
    }

    /**
     * Pushkara navamsa: the 7th and 9th navamsas of a fire sign, the 3rd and 5th of an earth sign, the 6th and 8th of an
     * air sign, the 1st and 3rd of a water sign. 24 padas, two in each sign (confirmed/nakshatras.md).
     */
    public boolean pushkara() {
        int n = numberInSign();
        return switch (rashi().element()) {
            case AGNI -> n == 7 || n == 9;
            case PRITHVI -> n == 3 || n == 5;
            case VAYU -> n == 6 || n == 8;
            case JALA -> n == 1 || n == 3;
            case AKASHA -> throw new IllegalStateException("no sign is of akasha");
        };
    }
}
