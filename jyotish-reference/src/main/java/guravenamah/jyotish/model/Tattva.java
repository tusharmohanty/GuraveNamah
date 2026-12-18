package guravenamah.jyotish.model;

/**
 * The five primordial elements, the forms of existence: solid, liquid, energy, gas and ether. They rule the nakshatras
 * ({@link Nakshatra#tattva()}); the first four are also the elements of the signs ({@link Rashi#element()}). The two
 * are separate facts: Ashwini is of earth, and lies in Aries, a sign of fire.
 */
public enum Tattva {
    PRITHVI("Earth"), JALA("Water"), AGNI("Fire"), VAYU("Air"), AKASHA("Ether");

    private final String western;

    Tattva(String western) {
        this.western = western;
    }

    /** "Prithvi". */
    public String displayName() {
        return Names.display(this);
    }

    /** "Earth". */
    public String western() {
        return western;
    }
}
