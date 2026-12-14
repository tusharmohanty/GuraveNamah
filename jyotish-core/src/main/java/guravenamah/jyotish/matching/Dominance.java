package guravenamah.jyotish.matching;

/** Who has the upper hand in a couple. */
public enum Dominance {
    HUSBAND("the husband dominates"),
    WIFE("the wife dominates"),
    CONTESTED("neither dominates: the struggle for control goes on");

    private final String text;

    Dominance(String text) {
        this.text = text;
    }

    /** For display. */
    public String text() {
        return text;
    }
}
