package guravenamah.jyotish.model;

import java.time.Instant;
import java.util.List;

/**
 * A graha in transit read against a natal chart (gochara).
 *
 * @param houseFromLagna  whole-sign house counted from the natal lagna
 * @param houseFromMoon   whole-sign house counted from the natal Moon (classical gochara reference)
 * @param bindus          the transiting graha's own BAV bindus in that sign in the natal ashtakavarga, -1 for the nodes
 * @param sav             natal sarvashtakavarga bindus of that sign
 * @param overNatal       natal grahas in the same sign within the orb
 */
public record Transit(Instant when, Graha graha, Longitude longitude, boolean retrograde, int houseFromLagna,
                      int houseFromMoon, int bindus, int sav, List<Graha> overNatal) {
}
