package guravenamah.jyotish;

import guravenamah.jyotish.calc.AspectCalculator;
import guravenamah.jyotish.calc.ChartBuilder;
import guravenamah.jyotish.calc.DignityCalculator;
import guravenamah.jyotish.calc.LordshipCalculator;
import guravenamah.jyotish.calc.RelationshipCalculator;
import guravenamah.jyotish.calc.VargaCalculator;
import guravenamah.jyotish.calc.impl.ParashariAspectCalculator;
import guravenamah.jyotish.calc.impl.ParashariDignityCalculator;
import guravenamah.jyotish.calc.impl.ParashariLordshipCalculator;
import guravenamah.jyotish.calc.impl.ParashariRelationshipCalculator;
import guravenamah.jyotish.calc.impl.ParashariVargaCalculator;
import guravenamah.jyotish.calc.impl.SwissEphChartBuilder;
import guravenamah.jyotish.model.Conventions;

/**
 * One place that wires the Parashari implementations together for a set of conventions.
 * Later layers (strength, yogas, dashas, scoring) take their calculators from here.
 */
public record Parashari(Conventions conventions, ChartBuilder charts, AspectCalculator aspects,
                        RelationshipCalculator relationships, DignityCalculator dignity,
                        LordshipCalculator lordship, VargaCalculator vargas) {

    public static Parashari create(Conventions c) {
        RelationshipCalculator rel = new ParashariRelationshipCalculator();
        return new Parashari(c, new SwissEphChartBuilder(c), new ParashariAspectCalculator(c), rel,
                new ParashariDignityCalculator(c, rel), new ParashariLordshipCalculator(), new ParashariVargaCalculator());
    }

    /** Project conventions (Lahiri, whole-sign, mean node, ...). */
    public static Parashari standard() {
        return create(Conventions.PROJECT);
    }
}
