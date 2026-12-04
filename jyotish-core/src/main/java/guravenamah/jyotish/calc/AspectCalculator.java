package guravenamah.jyotish.calc;

import guravenamah.jyotish.model.Aspect;
import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Graha;

import java.util.List;

/** Graha drishti (BPHS ch. 26). */
public interface AspectCalculator {
    /** Every house the graha aspects, partial ones included. */
    List<Aspect> aspectsCastBy(Chart chart, Graha graha);

    /** Every aspect falling on a house (1..12). */
    List<Aspect> aspectsOnHouse(Chart chart, int house);

    /** Aspects on the house a graha occupies, excluding the graha itself. */
    default List<Aspect> aspectsOnGraha(Chart chart, Graha graha) {
        return aspectsOnHouse(chart, chart.houseOf(graha)).stream().filter(a -> a.from() != graha).toList();
    }
}
