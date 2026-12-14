package guravenamah.jyotish.activation;

import guravenamah.jyotish.Parashari;
import guravenamah.jyotish.matching.NadiMatch;
import guravenamah.jyotish.model.BirthData;
import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Dignity;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.GrahaPosition;
import guravenamah.jyotish.model.Lordship;
import guravenamah.jyotish.scoring.FiveLayerScorer;
import guravenamah.jyotish.scoring.PlanetScore;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * What a presentation layer asks for, with every judgement already made. A web page, a report or a command line
 * formats these answers; it never applies a rule itself.
 */
public final class ChartReader {
    private final Parashari p;
    private final FiveLayerScorer scorer;
    private final DashaTransitActivation activation;

    public ChartReader() {
        this(Parashari.standard());
    }

    public ChartReader(Parashari p) {
        this.p = p;
        this.scorer = new FiveLayerScorer(p);
        this.activation = new DashaTransitActivation(p);
    }

    /** The birth chart with its dasha and ashtakavarga, computed once and passed to the other methods. */
    public NatalReading read(BirthData birth) {
        return activation.read(p.charts().build(birth));
    }

    /** The nine planets, Sun to Ketu. */
    public List<PlanetReading> planets(NatalReading nr) {
        Map<Graha, PlanetScore> scores = scorer.score(nr.chart()).planets();
        return Arrays.stream(Graha.values()).map(g -> planet(nr, g, scores.get(g))).toList();
    }

    /** The houses lit at a moment, with the reasons. */
    public Activation at(NatalReading nr, Instant when) {
        return activation.at(nr, when, true);
    }

    /** The houses lit in each of the first {@code months} months of life. */
    public Timeline timeline(NatalReading nr, int months) {
        List<List<HouseHeat>> rows = new ArrayList<>(months);
        for (int m = 0; m < months; m++) {
            rows.add(activation.at(nr, Timeline.middleOf(nr.birth(), m), false).houses());
        }
        return new Timeline(nr.birth(), List.copyOf(rows));
    }

    /** A couple compared by the nadis of their janma nakshatras. */
    public NadiMatch nadiMatch(NatalReading husband, NatalReading wife) {
        return NadiMatch.of(husband.chart(), wife.chart());
    }

    private PlanetReading planet(NatalReading nr, Graha g, PlanetScore score) {
        Chart c = nr.chart();
        GrahaPosition pos = c.position(g);
        return new PlanetReading(g, pos.longitude(), c.houseOf(g), !g.isNode() && pos.retrograde(),
                nr.natural().get(g) > 0, nr.functional().get(g),
                !g.isNode() && p.lordship().lordship(c, g).has(Lordship.Role.YOGAKARAKA),
                judged(g, p.dignity().dignity(c, g)), c.housesOwnedBy(g), score.e(), score.r());
    }

    /** The nodes have only sign dignities; friendship with a sign's lord is not judged for them. */
    static Dignity judged(Graha g, Dignity d) {
        if (!g.isNode()) return d;
        return switch (d) {
            case EXALTED, MOOLATRIKONA, OWN_SIGN, DEBILITATED -> d;
            default -> null;
        };
    }
}
