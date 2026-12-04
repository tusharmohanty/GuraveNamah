package guravenamah.jyotish.calc;

import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.Relationship;

/** Friendship between grahas: how {@code of} regards {@code toward}. */
public interface RelationshipCalculator {
    Relationship.Natural natural(Graha of, Graha toward);

    Relationship.Temporary temporary(Chart chart, Graha of, Graha toward);

    Relationship.Compound compound(Chart chart, Graha of, Graha toward);
}
