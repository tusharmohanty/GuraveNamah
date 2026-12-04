package guravenamah.jyotish.model;

/**
 * A graha drishti on a house (whole-sign, BPHS ch. 26).
 *
 * @param from         the aspecting graha
 * @param house        aspected house, 1..12 from the lagna
 * @param distance     houses counted inclusively from the graha (7 = opposite)
 * @param strength     fraction of a full aspect: 0.25, 0.5, 0.75 or 1.0
 * @param special      true for the extra full aspects of Mars (4, 8), Jupiter (5, 9) and Saturn (3, 10)
 */
public record Aspect(Graha from, int house, int distance, double strength, boolean special) {
    public boolean isFull() {
        return strength >= 1.0;
    }
}
