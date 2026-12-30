package guravenamah.jyotish.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * The nine grahas of Parashari astrology (BPHS ch. 3). Outer planets play no part. Code refers to a graha only by
 * these constants; its names, western and Indian, are kept here for input and display. The last names are others
 * that {@link #find} accepts.
 */
public enum Graha {
    SUN("Surya", NaturalNature.MALEFIC, "Ravi"),
    MOON("Chandra", NaturalNature.VARIABLE, "Soma"),
    MARS("Mangala", NaturalNature.MALEFIC, "Mangal", "Kuja"),
    MERCURY("Budha", NaturalNature.VARIABLE),
    JUPITER("Guru", NaturalNature.BENEFIC, "Brihaspati"),
    VENUS("Shukra", NaturalNature.BENEFIC, "Bhrigu"),
    SATURN("Shani", NaturalNature.MALEFIC),
    RAHU("Rahu", NaturalNature.MALEFIC),
    KETU("Ketu", NaturalNature.MALEFIC);

    /** Moon (bright or dark) and Mercury (by association) depend on the chart. */
    public enum NaturalNature { BENEFIC, MALEFIC, VARIABLE }

    private static final Names<Graha> NAMES = new Names<>(values(), g -> {
        List<String> all = new ArrayList<>(g.otherNames);
        all.add(g.western());
        all.add(g.sanskrit);
        return all;
    });

    private final String sanskrit;
    private final NaturalNature nature;
    private final List<String> otherNames;

    Graha(String sanskrit, NaturalNature nature, String... otherNames) {
        this.sanskrit = sanskrit;
        this.nature = nature;
        this.otherNames = List.of(otherNames);
    }

    /** A western or Indian name, with or without accents: Venus, Shukra, Sukra, Śukra. Empty if it is not known. */
    public static Optional<Graha> find(String name) {
        return NAMES.find(name);
    }

    /** "Venus". Rahu and Ketu have no other western name. */
    public String western() {
        return Names.display(this);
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

    /** Sun to Saturn: the seven grahas that own signs and have classical dignities. Also the order of their weekdays. */
    public static final Graha[] SEVEN = {SUN, MOON, MARS, MERCURY, JUPITER, VENUS, SATURN};

    /**
     * The seven by speed, slowest first; the Sun's place is the Earth's motion around it. Each hora of a day goes to the
     * next in this order ({@link Vara#horaLord}, confirmed/vara-hora.md).
     */
    public static final List<Graha> BY_SPEED = List.of(SATURN, JUPITER, MARS, SUN, VENUS, MERCURY, MOON);
}
