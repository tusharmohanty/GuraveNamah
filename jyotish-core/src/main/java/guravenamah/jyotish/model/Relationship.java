package guravenamah.jyotish.model;

/** Natural (naisargika), temporary (tatkalika) and compound (panchadha) friendship. */
public final class Relationship {
    private Relationship() {
    }

    public enum Natural { FRIEND, NEUTRAL, ENEMY }

    public enum Temporary { FRIEND, ENEMY }

    public enum Compound { GREAT_FRIEND, FRIEND, NEUTRAL, ENEMY, GREAT_ENEMY }
}
