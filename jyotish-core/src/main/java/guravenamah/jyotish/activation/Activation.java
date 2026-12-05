package guravenamah.jyotish.activation;

import guravenamah.jyotish.model.Dasa;
import guravenamah.jyotish.model.Transit;

import java.time.Instant;
import java.util.List;

/**
 * Which houses the running dasha and the transits light up at one moment.
 *
 * @param running    MD, AD, PD running at {@code at}
 * @param relations  AD from MD, then PD from AD
 * @param houses     houses 1..12
 * @param transits   the transiting grahas that count (Sun, Mars, Jupiter, Saturn, Rahu, Ketu)
 */
public record Activation(Instant at, List<Dasa> running, List<LordRelation> relations, List<HouseHeat> houses,
                         List<Transit> transits) {
    public HouseHeat house(int n) {
        return houses.get(n - 1);
    }
}
