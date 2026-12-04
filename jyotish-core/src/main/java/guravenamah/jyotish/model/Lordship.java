package guravenamah.jyotish.model;

import java.util.List;
import java.util.Set;

/**
 * What a graha rules in a chart and the functional nature that follows (BPHS ch. 34).
 *
 * @param houses   houses owned (empty for Rahu and Ketu)
 * @param roles    house-role tags derived from the houses
 * @param nature   overall functional nature
 */
public record Lordship(Graha graha, List<Integer> houses, Set<Role> roles, FunctionalNature nature) {
    public enum Role {
        LAGNA_LORD, KENDRA_LORD, TRIKONA_LORD, TRISHADAYA_LORD, DUSTHANA_LORD, EIGHTH_LORD,
        NEUTRAL_LORD, MARAKA, YOGAKARAKA
    }

    public enum FunctionalNature { BENEFIC, MALEFIC, NEUTRAL, MIXED }

    public boolean has(Role r) {
        return roles.contains(r);
    }
}
