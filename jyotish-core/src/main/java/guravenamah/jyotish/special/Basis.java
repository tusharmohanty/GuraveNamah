package guravenamah.jyotish.special;

/** Why a planet is the significator of a special nakshatra (see {@link SpecialReading}). */
public enum Basis {
    OCCUPANT("in the nakshatra"),
    LORD("its lord, as it is empty"),
    NODE_LORD("its lord, a node, and who is with it, as it is empty");

    private final String text;

    Basis(String text) {
        this.text = text;
    }

    public String text() {
        return text;
    }
}
