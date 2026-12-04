package guravenamah.jyotish.calc;

import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Yogas;

/** Yogas and special placements (BPHS ch. 75 onward). */
public interface YogaCalculator {
    Yogas yogas(Chart chart);
}
