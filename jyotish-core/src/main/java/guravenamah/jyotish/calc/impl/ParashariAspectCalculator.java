package guravenamah.jyotish.calc.impl;

import guravenamah.jyotish.calc.AspectCalculator;
import guravenamah.jyotish.model.Aspect;
import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Conventions;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.rules.AspectRules;

import java.util.ArrayList;
import java.util.List;

/** Whole-sign graha drishti with BPHS ch. 26 quarter strengths. */
public final class ParashariAspectCalculator implements AspectCalculator {
    private final Conventions conventions;

    public ParashariAspectCalculator(Conventions conventions) {
        this.conventions = conventions;
    }

    @Override
    public List<Aspect> aspectsCastBy(Chart chart, Graha g) {
        int from = chart.houseOf(g);
        List<Aspect> out = new ArrayList<>();
        for (int d = 2; d <= 12; d++) {
            double s = AspectRules.strength(g, d, conventions);
            if (s > 0) {
                int house = Math.floorMod(from + d - 2, 12) + 1;
                out.add(new Aspect(g, house, d, s, AspectRules.isSpecial(g, d)));
            }
        }
        return out;
    }

    @Override
    public List<Aspect> aspectsOnHouse(Chart chart, int house) {
        List<Aspect> out = new ArrayList<>();
        for (Graha g : Graha.values()) {
            for (Aspect a : aspectsCastBy(chart, g)) if (a.house() == house) out.add(a);
        }
        return out;
    }
}
