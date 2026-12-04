package guravenamah.jyotish.scoring;

import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.Yogas.MahapurushaName;

/**
 * One planet through layers 1-4 of the Planet Strength Model. Names follow the model doc.
 *
 * @param nn   layer 1, inner strength, 0..1
 * @param ps   layer 2, positional strength, 0..1
 * @param k    capacity, 0.5 nn + 0.5 ps
 * @param c    combustion multiplier, 0.5..1
 * @param d    dispositor term, -1..1
 * @param n    nakshatra-lord term, -1..1 [Invented, kept by Tushar's decision]
 * @param g    aspects and war on capacity (drik + yuddha) / 30, -1..1
 * @param mks  marana karaka sthana, -1..0
 * @param gr   grahana dosha (Sun or Moon only), -1..0
 * @param sc   capacity influences, clip(0.3 d + 0.25 n + 0.25 g + 0.2 (mks + gr))
 * @param e    effective capacity, k * c * (1 + 0.25 sc)
 * @param kt   kartari on the planet: +1 shubha, -1 papa, -0.5 one malefic side only, 0 otherwise
 * @param phi  influence of planets joining or aspecting it, each the mean of natural and functional nature, -1..1
 * @param i    direction influences, clip(0.5 kt + 0.5 phi)
 * @param f    functional score by lagna (BPHS ch. 34), -1..1
 * @param h    house occupied, -1..1
 * @param fNl  nakshatra lord's functional score
 * @param o    0.6 f + 0.2 h + 0.2 fNl
 * @param r    net result, e * clip(o + 0.25 i)
 * @param vargottama   navamsa sign = rasi sign; ps includes a +0.1 bonus for it [Invented]
 * @param mahapurusha  the Pancha Mahapurusha yoga this planet forms (BPHS 75.1-2), or null. Recorded, not scored:
 *                     its conditions (own or exaltation sign, kendra) already raise nn, ps and h
 */
public record PlanetScore(Graha graha, double nn, double ps, double k, double c, double d, double n, double g,
                          double mks, double gr, double sc, double e, double kt, double phi, double i, double f,
                          double h, double fNl, double o, double r,
                          boolean vargottama, MahapurushaName mahapurusha) {
}
