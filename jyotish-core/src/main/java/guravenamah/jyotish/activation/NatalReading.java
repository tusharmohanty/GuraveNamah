package guravenamah.jyotish.activation;

import guravenamah.jyotish.model.Ashtakavarga;
import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.Vimshottari;

import java.util.Map;

/**
 * Everything about the birth chart that the activation needs, computed once.
 *
 * @param functional  functional score by lagna (Planet Strength Model layer 4), -1..1; 0 for the nodes
 * @param natural     +1 natural benefic or yogakaraka, -1 otherwise (Moon by the 72° rule, Mercury by company)
 */
public record NatalReading(Chart chart, Vimshottari dasha, Ashtakavarga ashtakavarga,
                           Map<Graha, Double> functional, Map<Graha, Double> natural) {

    /** Direction of a planet as a dasha lord or influence: -(0.5 natural + 0.5 functional), so +1 is hot. */
    public double heat(Graha g) {
        return -(0.5 * natural.get(g) + 0.5 * functional.get(g));
    }
}
