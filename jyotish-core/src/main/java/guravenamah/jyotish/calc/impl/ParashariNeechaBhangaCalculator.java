package guravenamah.jyotish.calc.impl;

import guravenamah.jyotish.calc.AspectCalculator;
import guravenamah.jyotish.calc.DignityCalculator;
import guravenamah.jyotish.calc.NeechaBhangaCalculator;
import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Conventions;
import guravenamah.jyotish.model.Dignity;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.NeechaBhanga;
import guravenamah.jyotish.model.NeechaBhanga.Rule;
import guravenamah.jyotish.model.Rashi;
import guravenamah.jyotish.model.Varga;
import guravenamah.jyotish.rules.DignityRules;

import java.util.EnumSet;
import java.util.Set;

/**
 * Phaladeepika 7.26-30 (NB1-NB6) plus the flagged NB7-NB9. P = debilitated graha, D = its dispositor,
 * E = lord of its exaltation sign, X = the graha exalted in P's sign. Kendra = 1, 4, 7, 10 from lagna or Moon.
 */
public final class ParashariNeechaBhangaCalculator implements NeechaBhangaCalculator {
    private final Conventions conventions;
    private final DignityCalculator dignity;
    private final AspectCalculator aspects;

    public ParashariNeechaBhangaCalculator(Conventions conventions, DignityCalculator dignity, AspectCalculator aspects) {
        this.conventions = conventions;
        this.dignity = dignity;
        this.aspects = aspects;
    }

    @Override
    public NeechaBhanga neechaBhanga(Chart chart, Graha p) {
        if (dignity.dignity(chart, p) != Dignity.DEBILITATED) {
            return new NeechaBhanga(p, false, Set.of());
        }
        Rashi sign = chart.position(p).rashi();
        Graha d = sign.lord();
        Graha e = DignityRules.exaltation(p, conventions).sign().lord();
        Graha x = exaltedIn(sign);
        Set<Rule> met = EnumSet.noneOf(Rule.class);

        if (inKendra(chart, d)) met.add(Rule.NB1_DISPOSITOR_IN_KENDRA);
        if (inKendra(chart, e)) met.add(Rule.NB2_EXALTATION_LORD_IN_KENDRA);
        if (x != null && inKendra(chart, x)) met.add(Rule.NB3_EXALTED_PLANET_IN_KENDRA);
        if (isKendraDistance(chart.position(d).rashi().countTo(chart.position(e).rashi()))) {
            met.add(Rule.NB4_LORDS_MUTUAL_KENDRA);
        }
        if (d != p && aspects.aspectsCastBy(chart, d).stream()
                .anyMatch(a -> a.isFull() && a.house() == chart.houseOf(p))) {
            met.add(Rule.NB5_DISPOSITOR_ASPECTS);
        }
        if (inKendra(chart, p)) met.add(Rule.NB6_IN_KENDRA);

        Rashi d9 = ParashariVargaCalculator.sign(chart.position(p).longitude(), Varga.D9);
        if (d9 == DignityRules.exaltation(p, conventions).sign()) met.add(Rule.NB7_EXALTED_IN_NAVAMSA);
        boolean conjunct = chart.position(d).rashi() == sign || chart.position(e).rashi() == sign
                || (x != null && chart.position(x).rashi() == sign);
        boolean exchange = chart.position(d).rashi().lord() == p;
        if (conjunct || exchange) met.add(Rule.NB8_ASSOCIATION);
        if (p != Graha.SUN && p != Graha.MOON && chart.position(p).retrograde()) met.add(Rule.NB9_RETROGRADE);
        return new NeechaBhanga(p, true, met);
    }

    private boolean inKendra(Chart chart, Graha g) {
        Rashi s = chart.position(g).rashi();
        return isKendraDistance(chart.lagnaRashi().countTo(s))
                || isKendraDistance(chart.position(Graha.MOON).rashi().countTo(s));
    }

    private static boolean isKendraDistance(int n) {
        return n == 1 || n == 4 || n == 7 || n == 10;
    }

    /** The one of the seven grahas exalted in a sign, or null. */
    private Graha exaltedIn(Rashi sign) {
        for (Graha g : Graha.SEVEN) if (DignityRules.exaltation(g, conventions).sign() == sign) return g;
        return null;
    }
}
