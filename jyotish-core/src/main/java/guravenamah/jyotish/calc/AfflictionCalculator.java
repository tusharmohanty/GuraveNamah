package guravenamah.jyotish.calc;

import guravenamah.jyotish.model.Afflictions;
import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Graha;

/** Combustion, kartari, marana karaka sthana, kendradhipati dosha and retrogression for a graha. */
public interface AfflictionCalculator {
    Afflictions afflictions(Chart chart, Graha graha);

    /** Kartari on a house (1..12), e.g. the lagna. */
    guravenamah.jyotish.model.Afflictions.Kartari kartariOnHouse(Chart chart, int house);
}
