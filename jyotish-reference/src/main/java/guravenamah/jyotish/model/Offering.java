package guravenamah.jyotish.model;

/**
 * What is offered to the Shivalinga in the abhisheka on one's Tithi Pravesh, and what each offering is said to bring
 * (confirmed/tithi-pravesh.md). Reference only: the remedy is the same for everyone and every year, and nothing in a chart
 * changes it. The offering is chosen by need.
 */
public enum Offering {
    WATER("Water", "cleansing"),
    MILK("Raw milk, not boiled", "better health"),
    HONEY("Honey", "wealth"),
    LEAF("A green leaf", "an end to quarrels, and peace"),
    FLOWER("A flower", "love");

    /** The remedy the offerings belong to. */
    public static final String REMEDY = "On the day of your Tithi Pravesh, go to a temple with a Shivalinga and have an abhisheka "
            + "done in your name. The priest pours the offerings while you watch.";

    public static final Citation SOURCE = new Citation(Work.TITHI_PRAVESH_2, "there is one remedy that I must do", null, null,
            "confirmed/tithi-pravesh.md", "What each offering brings is his traditional teaching; milk for health does not replace "
            + "medical care.");

    private final String displayName, brings;

    Offering(String displayName, String brings) {
        this.displayName = displayName;
        this.brings = brings;
    }

    /** "Raw milk, not boiled". */
    public String displayName() {
        return displayName;
    }

    /** "better health". */
    public String brings() {
        return brings;
    }
}
