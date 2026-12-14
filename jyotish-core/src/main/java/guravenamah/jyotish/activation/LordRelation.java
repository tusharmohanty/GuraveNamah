package guravenamah.jyotish.activation;

import guravenamah.jyotish.model.Graha;

/**
 * Sign distance from one dasha lord to the next level's lord (AD from MD, PD from AD).
 *
 * @param distance  houses counted inclusively from {@code from}'s sign to {@code to}'s sign, 1..12
 * @param bias      heat added to the lower lord's contributions: +0.35 tense, -0.25 supportive, 0 otherwise
 */
public record LordRelation(Graha from, Graha to, int distance, Tone tone, double bias) {
    public enum Tone { TENSE, SUPPORTIVE, NEUTRAL }

    /** The same distance counted the other way, {@code to} back to {@code from}: 12 for 2, 8 for 6, 1 for 1. */
    public int reverseDistance() {
        return Math.floorMod(1 - distance, 12) + 1;
    }

    /** 2/12 and 6/8 are tense; same sign, kendras (4/10, 7) and trines (5/9) support; 3/11 is neutral. */
    public static LordRelation of(Graha from, Graha to, int distance) {
        return switch (distance) {
            case 2, 12, 6, 8 -> new LordRelation(from, to, distance, Tone.TENSE, 0.35);
            case 1, 4, 5, 7, 9, 10 -> new LordRelation(from, to, distance, Tone.SUPPORTIVE, -0.25);
            default -> new LordRelation(from, to, distance, Tone.NEUTRAL, 0);
        };
    }
}
