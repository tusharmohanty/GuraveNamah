package guravenamah.jyotish.model;

/** Sign dignity, strongest first (rulebook "Dignity ranking"). */
public enum Dignity {
    EXALTED("exalted"), MOOLATRIKONA("in its moolatrikona"), OWN_SIGN("in its own sign"), GREAT_FRIEND("in a great friend's sign"),
    FRIEND("in a friend's sign"), NEUTRAL("in a neutral's sign"), ENEMY("in an enemy's sign"), GREAT_ENEMY("in a great enemy's sign"),
    DEBILITATED("debilitated");

    private final String text;

    Dignity(String text) {
        this.text = text;
    }

    /** This dignity as judged for a planet: the nodes have only sign dignities, so for them a friendship with a sign's lord is null. */
    public Dignity judgedFor(Graha g) {
        return switch (this) {
            case EXALTED, MOOLATRIKONA, OWN_SIGN, DEBILITATED -> this;
            default -> g.isNode() ? null : this;
        };
    }

    /** For display: "in its own sign". */
    public String text() {
        return text;
    }
}
