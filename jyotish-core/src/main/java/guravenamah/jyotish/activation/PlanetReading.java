package guravenamah.jyotish.activation;

import guravenamah.jyotish.model.Dignity;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.Longitude;

import java.util.List;

/**
 * One planet of a birth chart as it is shown to a reader: every judgement already made.
 *
 * @param retrograde  false for the nodes: they always move backwards, so it says nothing about them
 * @param benefic     natural benefic, or yogakaraka in this chart
 * @param functional  functional score by lagna, -1..1
 * @param dignity     null when it is not judged: the nodes have only sign dignities, no friendship with a sign's lord
 *                    (confirmed/node-dignities.md)
 * @param owns        houses owned, as primary lord or co-lord
 * @param strength    effective strength E of the Planet Strength Model: K x C x (1 + 0.25 SC)
 * @param result      its net result R: E x clip(O + 0.25 I)
 */
public record PlanetReading(Graha graha, Longitude longitude, int house, boolean retrograde, boolean benefic,
                            double functional, boolean yogakaraka, Dignity dignity, List<Integer> owns,
                            double strength, double result) {
}
