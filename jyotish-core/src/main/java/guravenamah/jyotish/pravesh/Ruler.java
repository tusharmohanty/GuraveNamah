package guravenamah.jyotish.pravesh;

import guravenamah.jyotish.model.Citation;
import guravenamah.jyotish.model.Dignity;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.GrahaPosition;
import guravenamah.jyotish.model.Work;

import java.util.List;

/**
 * The ruler of a tithi pravesh year: the lord of the hora it begins in (confirmed/tithi-pravesh.md), as it stands in the
 * year chart.
 *
 * @param house where it sits, 1..12 from the year chart's lagna
 * @param owns  the houses of the year chart it owns, as lord or co-lord
 */
public record Ruler(Graha graha, GrahaPosition position, int house, List<Integer> owns, Dignity dignity) {
    public static final Citation SOURCE = new Citation(Work.TITHI_PRAVESH_5, "the planet who rules that hour is the most important planet",
            null, null, "confirmed/tithi-pravesh.md", null);
}
