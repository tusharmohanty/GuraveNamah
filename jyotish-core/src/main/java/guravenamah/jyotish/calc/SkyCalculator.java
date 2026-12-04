package guravenamah.jyotish.calc;

import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Sky;

/** Sunrise, sunset, local noon, declinations and mean longitudes for a timed chart. */
public interface SkyCalculator {
    Sky sky(Chart chart);
}
