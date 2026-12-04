package guravenamah.jyotish.calc;

import guravenamah.jyotish.model.BirthData;
import guravenamah.jyotish.model.Chart;

/** Birth data to a D1 chart. The ephemeris behind it is an implementation detail. */
public interface ChartBuilder {
    Chart build(BirthData birth);
}
