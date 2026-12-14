package guravenamah.jyotish.activation;

import guravenamah.jyotish.Charts;
import guravenamah.jyotish.model.BirthData;
import guravenamah.jyotish.model.Dignity;
import guravenamah.jyotish.model.Graha;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ChartReaderTest {
    static ChartReader reader;
    static NatalReading pindayu;

    /** BPHS Pindayu example (Santhanam vol 1), a public book chart. */
    @BeforeAll
    static void init() {
        Charts.loadNative();
        reader = new ChartReader();
        pindayu = reader.read(new BirthData("Pindayu example", LocalDate.of(1944, 5, 21), LocalTime.of(19, 1, 15),
                "Asia/Kolkata", 13.6667, 79.3333, null));
    }

    @Test
    void planetsInOrderWithTheirHouses() {
        List<PlanetReading> planets = reader.planets(pindayu);
        assertEquals(Arrays.asList(Graha.values()), planets.stream().map(PlanetReading::graha).toList());
        for (PlanetReading r : planets) {
            assertEquals(pindayu.chart().houseOf(r.graha()), r.house());
            assertEquals(pindayu.chart().housesOwnedBy(r.graha()), r.owns());
            if (r.graha().isNode()) assertFalse(r.retrograde(), "the nodes always move backwards, so it is not remarked on");
            else assertNotNull(r.dignity(), r.graha().name());
        }
    }

    /** confirmed/node-dignities.md: sign dignities only. */
    @Test
    void nodesHaveOnlySignDignities() {
        for (Graha node : List.of(Graha.RAHU, Graha.KETU)) {
            for (Dignity d : List.of(Dignity.EXALTED, Dignity.MOOLATRIKONA, Dignity.OWN_SIGN, Dignity.DEBILITATED)) {
                assertEquals(d, ChartReader.judged(node, d));
            }
            for (Dignity d : List.of(Dignity.GREAT_FRIEND, Dignity.FRIEND, Dignity.NEUTRAL, Dignity.ENEMY, Dignity.GREAT_ENEMY)) {
                assertNull(ChartReader.judged(node, d));
            }
        }
        assertEquals(Dignity.FRIEND, ChartReader.judged(Graha.MARS, Dignity.FRIEND));
    }

    @Test
    void timelineReadsTheMiddleOfEachMonth() {
        Timeline t = reader.timeline(pindayu, 3);
        assertEquals(Instant.parse("1944-05-21T12:31:15Z"), t.birth());
        assertEquals(3, t.houses().size());
        Instant middleOfThird = t.birth().plusSeconds(Timeline.MONTH.getSeconds() * 5 / 2);
        Activation a = reader.at(pindayu, middleOfThird);
        for (int h = 1; h <= 12; h++) {
            assertEquals(a.house(h).dasha().heat(), t.houses().get(2).get(h - 1).dasha().heat(), 1e-12);
            assertEquals(a.house(h).transit().activation(), t.houses().get(2).get(h - 1).transit().activation(), 1e-12);
        }
    }

    @Test
    void heatInAWord() {
        assertEquals(Layer.Tone.HOT, new Layer(1, 0.16, 1, List.of()).tone());
        assertEquals(Layer.Tone.MIXED, new Layer(1, 0.15, 1, List.of()).tone());
        assertEquals(Layer.Tone.MIXED, new Layer(0, 0, 0, List.of()).tone());
        assertEquals(Layer.Tone.COOL, new Layer(1, -0.16, 1, List.of()).tone());
    }

    @Test
    void distanceCountedBack() {
        int[][] pairs = {{1, 1}, {2, 12}, {3, 11}, {4, 10}, {5, 9}, {6, 8}, {7, 7}, {8, 6}, {12, 2}};
        for (int[] x : pairs) assertEquals(x[1], LordRelation.of(Graha.SUN, Graha.MOON, x[0]).reverseDistance());
    }
}
