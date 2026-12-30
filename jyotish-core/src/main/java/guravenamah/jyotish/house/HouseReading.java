package guravenamah.jyotish.house;

import guravenamah.jyotish.Parashari;
import guravenamah.jyotish.model.Bhava;
import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Dignity;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.Rashi;

import java.util.List;

/**
 * A house of a chart by its lord (confirmed/house-significations.md): the sign in it, and where each lord of that sign sits
 * and in what dignity. It states them; it does not weigh them.
 *
 * @param lords the lord of the sign, and the co-lord if the sign has one
 */
public record HouseReading(int house, Rashi sign, List<Lord> lords) {
    /**
     * @param house   where the lord sits, 1..12 from the chart's lagna
     * @param dignity null for a node outside its sign dignities, whose friendships are not judged
     */
    public record Lord(Graha graha, int house, Rashi sign, Dignity dignity, boolean retrograde) {
    }

    public HouseReading {
        lords = List.copyOf(lords);
    }

    /** The twelve houses, from the lagna. */
    public static List<HouseReading> all(Parashari p, Chart chart) {
        return chart.bhavas().stream().map((Bhava b) -> new HouseReading(b.number(), b.rashi(),
                b.rashi().lords().stream().map(g -> lord(p, chart, g)).toList())).toList();
    }

    private static Lord lord(Parashari p, Chart chart, Graha g) {
        return new Lord(g, chart.houseOf(g), chart.position(g).rashi(), p.dignity().dignity(chart, g).judgedFor(g),
                !g.isNode() && chart.position(g).retrograde());
    }
}
