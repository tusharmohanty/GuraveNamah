package guravenamah.jyotish.calc;

import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.NeechaBhanga;

/** Cancellation of debilitation. */
public interface NeechaBhangaCalculator {
    NeechaBhanga neechaBhanga(Chart chart, Graha graha);
}
