package guravenamah.jyotish.calc.impl;

import guravenamah.jyotish.calc.DignityCalculator;
import guravenamah.jyotish.calc.RelationshipCalculator;
import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Conventions;
import guravenamah.jyotish.model.Dignity;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.GrahaPosition;
import guravenamah.jyotish.model.Rashi;
import guravenamah.jyotish.rules.DignityRules;

/**
 * Exalted, moolatrikona, own sign, else the compound relationship with the sign lord.
 * Overlaps follow the rulebook: Mercury in Virgo is exalted 0-15°, moolatrikona 15-20°, own 20-30°;
 * the Moon in Taurus is exalted 0-3° and moolatrikona 3-30°.
 */
public final class ParashariDignityCalculator implements DignityCalculator {
    private final Conventions conventions;
    private final RelationshipCalculator relationships;

    public ParashariDignityCalculator(Conventions conventions, RelationshipCalculator relationships) {
        this.conventions = conventions;
        this.relationships = relationships;
    }

    @Override
    public Dignity dignity(Chart chart, Graha g) {
        GrahaPosition p = chart.position(g);
        Rashi r = p.rashi();
        double deg = p.longitude().degreeInSign();
        DignityRules.Exaltation ex = DignityRules.exaltation(g, conventions);
        DignityRules.Moolatrikona mt = DignityRules.moolatrikona(g, conventions);

        if (r == ex.sign()) {
            // Exaltation sign shared with moolatrikona/own sign (Mercury in Virgo, Moon in Taurus):
            // the part from the moolatrikona start onwards is not counted as exalted.
            if (mt != null && mt.sign() == r && deg >= mt.from()) {
                return mt.contains(r, deg) ? Dignity.MOOLATRIKONA : Dignity.OWN_SIGN;
            }
            return Dignity.EXALTED;
        }
        if (r == ex.debilitationSign()) return Dignity.DEBILITATED;
        if (mt != null && mt.contains(r, deg)) return Dignity.MOOLATRIKONA;
        if (r.lords().contains(g)) return Dignity.OWN_SIGN;   // includes Rahu in Aquarius, Ketu in Scorpio
        return switch (relationships.compound(chart, g, r.lord())) {
            case GREAT_FRIEND -> Dignity.GREAT_FRIEND;
            case FRIEND -> Dignity.FRIEND;
            case NEUTRAL -> Dignity.NEUTRAL;
            case ENEMY -> Dignity.ENEMY;
            case GREAT_ENEMY -> Dignity.GREAT_ENEMY;
        };
    }
}
