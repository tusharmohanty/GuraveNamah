package guravenamah.jyotish.calc;

import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Varga;
import guravenamah.jyotish.model.VargaChart;

/** Divisional charts from the D1 longitudes (BPHS ch. 6). */
public interface VargaCalculator {
    VargaChart varga(Chart chart, Varga varga);

    boolean supports(Varga varga);
}
