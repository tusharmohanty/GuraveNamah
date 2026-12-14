package guravenamah.jyotish.model;

/** The three nadis of the nakshatras. */
public enum Nadi {
    ADYA, MADHYA, ANTYA;

    /** "Adya". */
    public String displayName() {
        return Names.display(this);
    }
}
