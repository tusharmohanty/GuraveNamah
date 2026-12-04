package guravenamah.jyotish.scoring;

import guravenamah.jyotish.model.Graha;

/**
 * One house through layer 5: hs = 0.35 l + 0.25 q + 0.2 v + 0.1 t + 0.1 c.
 *
 * @param l  lord's result plus 0.25 for its placement from the house
 * @param q  occupants and full aspects, by natural nature and capacity, -1..1
 * @param v  (SAV - 28) / 12, -1..1
 * @param t  kartari on the house: +1 shubha, -1 papa, 0 otherwise
 * @param c  house karaka (BPHS 32.34): clip(2 e - 1)
 * @param strength  the lord's capacity e: how forcefully the house's matters show, apart from whether they help
 *                  the native. An exalted 6th lord gives a strong 6th house (high strength) even when hs is low
 */
public record HouseScore(int house, Graha lord, double l, double q, double v, double t, double c, double hs,
                         double strength) {
}
