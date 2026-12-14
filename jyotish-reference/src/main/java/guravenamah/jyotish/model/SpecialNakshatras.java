package guravenamah.jyotish.model;

import java.util.Arrays;
import java.util.List;

/**
 * The star at each special place, counted from a starting nakshatra (confirmed/special-nakshatras.md). Both the lagna's
 * and the Moon's are counted from. This only counts: it says nothing of what a planet there, or the star's lord, brings.
 *
 * @param start the nakshatra counted as 1. Always one of the 27: a birth in Abhijit's arc keeps its own nakshatra.
 */
public record SpecialNakshatras(Nakshatra start) {
    public SpecialNakshatras {
        if (start == null) throw new IllegalArgumentException("the starting nakshatra is required");
    }

    public Star star(SpecialNakshatra s) {
        List<? extends Star> count = s.withAbhijit() ? Star.all() : Arrays.asList(Nakshatra.values());
        return count.get((count.indexOf(start) + s.number() - 1) % count.size());
    }
}
