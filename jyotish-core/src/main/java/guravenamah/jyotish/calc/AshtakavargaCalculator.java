package guravenamah.jyotish.calc;

import guravenamah.jyotish.model.Ashtakavarga;
import guravenamah.jyotish.model.Chart;

/** Bhinna and sarva ashtakavarga, the two reductions and the pindas. */
public interface AshtakavargaCalculator {
    Ashtakavarga ashtakavarga(Chart chart);
}
