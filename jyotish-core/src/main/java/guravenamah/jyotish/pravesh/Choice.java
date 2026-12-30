package guravenamah.jyotish.pravesh;

/** How a year's tithi pravesh was found among the returns of the birth angle (see {@link TithiPravesh}). */
public enum Choice {
    ONLY("the only return with the Sun in its birth sign"),
    CLOSER("the return with the Sun closer to its birth degree, of two in its birth sign"),
    OUTSIDE("the return with the Sun closest to its birth degree, as none falls in its birth sign");

    private final String text;

    Choice(String text) {
        this.text = text;
    }

    public String text() {
        return text;
    }
}
