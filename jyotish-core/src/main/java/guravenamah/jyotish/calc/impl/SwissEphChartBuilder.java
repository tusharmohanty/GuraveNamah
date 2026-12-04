package guravenamah.jyotish.calc.impl;

import guravenamah.ephemeris.Ayanamsa;
import guravenamah.ephemeris.ChartCalculator;
import guravenamah.ephemeris.ChartRequest;
import guravenamah.jyotish.calc.ChartBuilder;
import guravenamah.jyotish.model.BirthData;
import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Conventions;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.GrahaPosition;
import guravenamah.jyotish.model.Longitude;

import java.util.EnumMap;
import java.util.Map;

/** Builds charts from the Swiss Ephemeris engine (guravenamah.ephemeris), Lahiri ayanamsa. */
public final class SwissEphChartBuilder implements ChartBuilder {
    private final ChartCalculator engine = new ChartCalculator();
    private final Conventions conventions;

    public SwissEphChartBuilder(Conventions conventions) {
        this.conventions = conventions;
    }

    @Override
    public Chart build(BirthData b) {
        guravenamah.ephemeris.Chart raw = engine.compute(new ChartRequest(b.date(), b.time(), b.timeZone(),
                b.latitude(), b.longitude(), Ayanamsa.LAHIRI, conventions.trueNode(), 'W'));
        Map<Graha, GrahaPosition> pos = new EnumMap<>(Graha.class);
        for (guravenamah.ephemeris.Chart.Body body : raw.planets()) {
            Graha g = Graha.valueOf(body.name().toUpperCase());
            pos.put(g, new GrahaPosition(g, new Longitude(body.longitude()), body.speed(), body.latitude()));
        }
        return new Chart(b, raw.ayanamsa(), new Longitude(raw.lagna().longitude()), pos, raw.julianDayUt(),
                new Longitude(raw.mc()));
    }
}
