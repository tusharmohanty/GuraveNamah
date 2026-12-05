package guravenamah.jyotish.activation;

import java.util.List;

/**
 * Dasha or transit heat on one house.
 *
 * @param activation  how strongly the house is lit, raw² / (raw² + half²), 0..1
 * @param heat        weighted mean direction of the contributions, -1 cool .. +1 hot
 * @param raw         sum of the contribution weights
 * @param why         the contributions, empty when reasons were not requested
 */
public record Layer(double activation, double heat, double raw, List<Reason> why) {
}
