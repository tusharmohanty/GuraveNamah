package guravenamah.jyotish.calc.impl;

import guravenamah.jyotish.calc.RelationshipCalculator;
import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.Relationship.Compound;
import guravenamah.jyotish.model.Relationship.Natural;
import guravenamah.jyotish.model.Relationship.Temporary;
import guravenamah.jyotish.rules.FriendshipRules;

/** Naisargika, tatkalika and panchadha friendship (rulebook "Temporary and compound friendship"). */
public final class ParashariRelationshipCalculator implements RelationshipCalculator {
    @Override
    public Natural natural(Graha of, Graha toward) {
        return FriendshipRules.natural(of, toward);
    }

    /** Friend when {@code toward} is 2nd, 3rd, 4th, 10th, 11th or 12th from {@code of}. */
    @Override
    public Temporary temporary(Chart chart, Graha of, Graha toward) {
        int d = chart.position(of).rashi().countTo(chart.position(toward).rashi());
        return switch (d) {
            case 2, 3, 4, 10, 11, 12 -> Temporary.FRIEND;
            default -> Temporary.ENEMY;
        };
    }

    @Override
    public Compound compound(Chart chart, Graha of, Graha toward) {
        Natural n = natural(of, toward);
        boolean tf = temporary(chart, of, toward) == Temporary.FRIEND;
        return switch (n) {
            case FRIEND -> tf ? Compound.GREAT_FRIEND : Compound.NEUTRAL;
            case NEUTRAL -> tf ? Compound.FRIEND : Compound.ENEMY;
            case ENEMY -> tf ? Compound.NEUTRAL : Compound.GREAT_ENEMY;
        };
    }
}
