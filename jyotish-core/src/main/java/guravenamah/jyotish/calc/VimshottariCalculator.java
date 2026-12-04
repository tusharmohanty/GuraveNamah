package guravenamah.jyotish.calc;

import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Vimshottari;

/** Vimshottari dasha from the Moon's nakshatra. Needs a timed chart (Julian day). */
public interface VimshottariCalculator {
    /** @param depth 1 = mahadashas only, 2 = with antardashas, 3 = with pratyantardashas */
    Vimshottari vimshottari(Chart chart, int depth);
}
