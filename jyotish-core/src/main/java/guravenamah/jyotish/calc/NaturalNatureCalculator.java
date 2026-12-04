package guravenamah.jyotish.calc;

import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Graha;

/** Natural benefic or malefic in a given chart, resolving the Moon (bright/dark) and Mercury (company). */
public interface NaturalNatureCalculator {
    boolean isBenefic(Chart chart, Graha graha);

    default boolean isMalefic(Chart chart, Graha graha) {
        return !isBenefic(chart, graha);
    }
}
