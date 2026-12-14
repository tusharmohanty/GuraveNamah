package guravenamah.jyotish.model;

import java.util.ArrayList;
import java.util.List;

/**
 * One of the 28 stars: a nakshatra, or {@link Abhijit}, which comes between Uttara Ashadha and Shravana
 * (confirmed/special-nakshatras.md). Only counts that the rules make through 28 use this; everything else goes by the
 * 27 of {@link Nakshatra}.
 */
public sealed interface Star permits Nakshatra, Abhijit {
    /** The constant's name: PURVA_PHALGUNI, ABHIJIT. */
    String name();

    /** "Purva Phalguni". */
    String displayName();

    Graha lord();

    /** The sign it lies in, or the two it spans. */
    List<Rashi> rashis();

    /** Whether a position lies in this star. Abhijit lies over two nakshatras, so a position can be in two stars. */
    boolean holds(Longitude l);

    /** All 28 in order, Ashwini first; Abhijit is the 22nd. */
    static List<Star> all() {
        List<Star> all = new ArrayList<>(List.of(Nakshatra.values()));
        all.add(all.indexOf(Nakshatra.SHRAVANA), Abhijit.ABHIJIT);
        return List.copyOf(all);
    }
}
