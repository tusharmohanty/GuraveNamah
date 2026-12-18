package guravenamah.jyotish.model;

/**
 * The special nakshatras: places in the count from the lagna's or the Moon's nakshatra, each showing one side of life
 * (confirmed/special-nakshatras.md). Which star stands there: {@link SpecialNakshatras}.
 */
public enum SpecialNakshatra {
    JATI(4, "one's community and way of life, and the future of the family"),
    NAIDHANA(7, "death, or suffering like it"),
    KARMA(10, "work, office and duty to society"),
    DESHA(12, "one's country, and the land one is fated to go to"),
    SANGHATIKA(16, "marriage, and associations of every kind"),
    SAMUDAYIKA(18, "the sum of all one's karma, and who inherits it"),
    ADHANA(19, "one's roots, and the teacher who kindles spiritual knowledge"),
    VAINASHIKA(22, "destruction, which can bring spiritual realisation"),
    MANASA(25, "the mind: its driving thoughts, attitude and strength"),
    ABHISHEKA(28, "coronation: inheritance from elders, and a guru's blessing"),
    /** The same place counted through the 27 nakshatras, for the father. */
    ADHANA_27(19, "the father and his fortunes", false);

    private final int number;
    private final String meaning;
    private final boolean withAbhijit;

    SpecialNakshatra(int number, String meaning) {
        this(number, meaning, true);
    }

    SpecialNakshatra(int number, String meaning, boolean withAbhijit) {
        this.number = number;
        this.meaning = meaning;
        this.withAbhijit = withAbhijit;
    }

    /** Its place in the count, the starting nakshatra being 1. */
    public int number() {
        return number;
    }

    /** Whether the count goes through the 28 stars, Abhijit included, or the 27 nakshatras. */
    public boolean withAbhijit() {
        return withAbhijit;
    }

    /** "Jati". */
    public String displayName() {
        return Names.display(this);
    }

    /** "work, office and duty to society". */
    public String meaning() {
        return meaning;
    }
}
