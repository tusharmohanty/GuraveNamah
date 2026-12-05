package guravenamah.jyotish.activation;

/**
 * One contribution to a house's heat.
 *
 * @param text    plain-language cause, e.g. "MD Saturn aspects this house (10th)"
 * @param amount  weight added to the house before normalising
 * @param heat    direction of this contribution, -1 supportive (cool) .. +1 stressful (hot)
 */
public record Reason(String text, double amount, double heat) {
}
