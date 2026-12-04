package guravenamah.jyotish.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Vimshottari dasha of a chart (BPHS ch. 46).
 *
 * @param birthLord     lord of the Moon's nakshatra, whose mahadasha runs at birth
 * @param elapsed       fraction of the Moon's nakshatra already traversed at birth (0..1)
 * @param balanceYears  balance of the birth mahadasha, in dasha years
 * @param yearDays      days in one dasha year used for the dates
 * @param mahadashas    nine mahadashas from the birth lord (the first starts before birth), with sub-periods
 */
public record Vimshottari(Graha birthLord, double elapsed, double balanceYears, double yearDays,
                          List<Dasa> mahadashas) {

    /** The chain of periods running at {@code jd}: mahadasha, antardasha, ... as deep as computed. */
    public List<Dasa> runningAt(double jd) {
        List<Dasa> chain = new ArrayList<>();
        List<Dasa> level = mahadashas;
        while (!level.isEmpty()) {
            Dasa hit = null;
            for (Dasa d : level) {
                if (d.contains(jd)) {
                    hit = d;
                    break;
                }
            }
            if (hit == null) break;
            chain.add(hit);
            level = hit.sub();
        }
        return chain;
    }
}
