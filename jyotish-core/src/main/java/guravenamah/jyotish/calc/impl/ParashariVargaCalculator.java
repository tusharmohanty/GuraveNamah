package guravenamah.jyotish.calc.impl;

import guravenamah.jyotish.calc.VargaCalculator;
import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.Longitude;
import guravenamah.jyotish.model.Rashi;
import guravenamah.jyotish.model.Varga;
import guravenamah.jyotish.model.VargaChart;

import java.util.EnumMap;
import java.util.Map;

/** D1 and D9 so far; the other vargas follow the rulebook's divisional-chart section in a later step. */
public final class ParashariVargaCalculator implements VargaCalculator {

    @Override
    public boolean supports(Varga v) {
        return v == Varga.D1 || v == Varga.D9;
    }

    @Override
    public VargaChart varga(Chart chart, Varga v) {
        if (!supports(v)) throw new UnsupportedOperationException(v + " is not implemented yet");
        Map<Graha, Rashi> signs = new EnumMap<>(Graha.class);
        for (Graha g : Graha.values()) signs.put(g, sign(chart.position(g).longitude(), v));
        return new VargaChart(v, sign(chart.lagna(), v), signs);
    }

    static Rashi sign(Longitude lon, Varga v) {
        return switch (v) {
            case D1 -> lon.rashi();
            // Navamsa (BPHS ch. 6): nine 3°20' parts per sign, counted on continuously from Aries,
            // so movable signs start from themselves, fixed from the 9th, dual from the 5th.
            case D9 -> Rashi.values()[(int) Math.floor(lon.degrees() * 9.0 / 30.0) % 12];
            default -> throw new UnsupportedOperationException(v.name());
        };
    }
}
