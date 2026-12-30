package guravenamah.jyotish.drishti;

import guravenamah.jyotish.Parashari;
import guravenamah.jyotish.model.Aspect;
import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Citation;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.Work;

import java.util.Arrays;
import java.util.List;

/**
 * What one planet of a chart looks at, in both ways (confirmed/aspects.md, confirmed/rashi-drishti.md).
 *
 * @param graha its graha drishti, full and partial
 * @param rashi the houses its sign aspects, which the planet aspects with it: 1..12, in order
 */
public record DrishtiReading(Graha from, List<Aspect> graha, List<Integer> rashi) {
    public static final Citation GRAHA_SOURCE = new Citation(Work.BPHS, "ch. 26, vv. 3–4", null, null, "confirmed/aspects.md",
            "It gives Rahu and Ketu no aspects; their 5th, 7th and 9th are a later convention, which this project follows.");
    public static final Citation RASHI_SOURCE = new Citation(Work.BPHS, "Aspects Of The Signs", null, null, "confirmed/rashi-drishti.md", null);

    public DrishtiReading {
        graha = List.copyOf(graha);
        rashi = List.copyOf(rashi);
    }

    /** The nine planets, Sun to Ketu. */
    public static List<DrishtiReading> all(Parashari p, Chart chart) {
        return Arrays.stream(Graha.values()).map(g -> new DrishtiReading(g, p.aspects().aspectsCastBy(chart, g),
                chart.position(g).rashi().aspects().stream().map(chart::houseOf).sorted().toList())).toList();
    }
}
