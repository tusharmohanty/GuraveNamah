package guravenamah.jyotish.calc;

import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.Lordship;

/** House lordship and functional nature by lagna (BPHS ch. 34). */
public interface LordshipCalculator {
    Lordship lordship(Chart chart, Graha graha);
}
