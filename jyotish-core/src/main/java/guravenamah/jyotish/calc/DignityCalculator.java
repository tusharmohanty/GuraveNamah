package guravenamah.jyotish.calc;

import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Dignity;
import guravenamah.jyotish.model.Graha;

/** Sign dignity of a graha in a chart (BPHS ch. 3). */
public interface DignityCalculator {
    Dignity dignity(Chart chart, Graha graha);
}
