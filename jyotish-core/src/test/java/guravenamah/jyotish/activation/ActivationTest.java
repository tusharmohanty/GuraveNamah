package guravenamah.jyotish.activation;

import guravenamah.jyotish.Charts;
import guravenamah.jyotish.Parashari;
import guravenamah.jyotish.model.BirthData;
import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Dignity;
import guravenamah.jyotish.model.Graha;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class ActivationTest {
    static final Parashari P = Parashari.standard();
    static DashaTransitActivation act;

    @BeforeAll
    static void init() {
        Charts.loadNative();
        act = new DashaTransitActivation(P);
    }

    /** BPHS Pindayu example (Santhanam vol 1), a public book chart. */
    @Test
    void shapeAndRanges() {
        Chart c = P.charts().build(new BirthData("Pindayu example", LocalDate.of(1944, 5, 21), LocalTime.of(19, 1, 15),
                "Asia/Kolkata", 13.6667, 79.3333, null));
        NatalReading nr = act.read(c);
        Activation a = act.at(nr, Instant.parse("1980-06-01T00:00:00Z"), true);
        assertEquals(3, a.running().size());
        assertEquals(2, a.relations().size());
        assertEquals(12, a.houses().size());
        assertEquals(6, a.transits().size());
        Graha md = a.running().get(0).lord();
        // The MD lord's own house is always lit by the dasha.
        int home = c.houseOf(md);
        assertTrue(a.house(home).dasha().activation() > 0.5, "MD house " + home);
        assertTrue(a.house(home).dasha().why().stream().anyMatch(r -> r.text().startsWith("MD " + DashaTransitActivation.name(md) + " sits here")));
        for (HouseHeat h : a.houses()) {
            for (Layer l : List.of(h.dasha(), h.transit())) {
                assertTrue(l.activation() >= 0 && l.activation() < 1);
                assertTrue(l.heat() >= -1 && l.heat() <= 1);
            }
        }
        // Without reasons the numbers are the same.
        Activation b = act.at(nr, a.at(), false);
        assertEquals(a.house(5).dasha().heat(), b.house(5).dasha().heat(), 1e-12);
        assertTrue(b.house(5).dasha().why().isEmpty());
    }

    /** Ties to a house: sits > aspects > only owns, and two ties add up. */
    @Test
    void gradedTies() {
        var sits = new DashaTransitActivation.Ties(true, 0, false);
        var aspects = new DashaTransitActivation.Ties(false, 7, false);
        var owns = new DashaTransitActivation.Ties(false, 0, true);
        var aspectsAndOwns = new DashaTransitActivation.Ties(false, 7, true);
        assertTrue(sits.amount() > aspects.amount() && aspects.amount() > owns.amount());
        assertTrue(aspectsAndOwns.amount() > aspects.amount());
        assertEquals("aspects and owns this house (7th)", aspectsAndOwns.direct());
        assertEquals("who aspects and owns this house (7th)", aspectsAndOwns.passed());
        assertEquals("sits here and owns it", new DashaTransitActivation.Ties(true, 0, true).direct());
        assertEquals("who owns this house", owns.passed());

        Chart c = P.charts().build(new BirthData("Pindayu example", LocalDate.of(1944, 5, 21), LocalTime.of(19, 1, 15),
                "Asia/Kolkata", 13.6667, 79.3333, null));
        Activation a = act.at(act.read(c), Instant.parse("1980-06-01T00:00:00Z"), true);
        String md = "MD " + DashaTransitActivation.name(a.running().get(0).lord()) + " ";
        double sit = 0, aspect = 0, own = Double.MAX_VALUE;
        for (HouseHeat h : a.houses()) {
            for (Reason r : h.dasha().why()) {
                assertFalse(r.text().contains("dispositor of") && !r.text().contains("karaka"), r.text());
                if (r.text().equals(md + "sits here")) sit = r.amount();
                if (r.text().startsWith(md + "aspects this house")) aspect = r.amount();
                if (r.text().equals(md + "owns this house")) own = Math.min(own, r.amount());
            }
        }
        assertTrue(sit > aspect && aspect > 0, "sits " + sit + " aspects " + aspect);
        if (own < Double.MAX_VALUE) assertTrue(aspect > own, "aspects " + aspect + " owns " + own);
    }

    @Test
    void strengthAndGrowth() {
        Chart c = P.charts().build(new BirthData("Pindayu example", LocalDate.of(1944, 5, 21), LocalTime.of(19, 1, 15),
                "Asia/Kolkata", 13.6667, 79.3333, null));
        NatalReading nr = act.read(c);
        boolean grows = false, flat = false, dignified = false;
        for (Graha g : Graha.values()) {
            boolean vargottama = nr.navamsa().sign(g) == c.position(g).rashi();
            Dignity d = P.dignity().dignity(c, g);
            double points = switch (d) { case EXALTED -> 60; case MOOLATRIKONA -> 45; case OWN_SIGN -> 30; default -> 0; };
            dignified |= points > 0;
            // Vargottama adds a quarter; dignity adds up to a quarter by its BPHS points out of 60.
            assertEquals(1 + (vargottama ? 0.25 : 0) + 0.25 * points / 60, act.strength(nr, g), 1e-12, g.name());
            if (c.bhava(c.houseOf(g)).isUpachaya()) {
                grows = true;
                assertEquals(0.75, DashaTransitActivation.growth(c, g, 0), 1e-12);
                assertEquals(1.0, DashaTransitActivation.growth(c, g, 0.5), 1e-12);
                assertEquals(1.25, DashaTransitActivation.growth(c, g, 1), 1e-12);
            } else {
                flat = true;
                assertEquals(1.0, DashaTransitActivation.growth(c, g, 0.9), 1e-12);
            }
        }
        assertTrue(grows && flat, "the example chart has planets both in and out of upachaya houses");
        assertTrue(dignified, "the example chart has a planet exalted or in its own sign or moolatrikona");
    }

    @Test
    void lordRelations() {
        assertEquals(LordRelation.Tone.TENSE, LordRelation.of(Graha.SUN, Graha.MOON, 6).tone());
        assertEquals(LordRelation.Tone.TENSE, LordRelation.of(Graha.SUN, Graha.MOON, 12).tone());
        assertEquals(LordRelation.Tone.SUPPORTIVE, LordRelation.of(Graha.SUN, Graha.MOON, 9).tone());
        assertEquals(LordRelation.Tone.NEUTRAL, LordRelation.of(Graha.SUN, Graha.MOON, 3).tone());
    }

    /**
     * Private charts stay out of the repo. HEAT_CHART="date,time,zone,lat,lon" prints the most lit houses for
     * HEAT_DATES="2009-06-15,2024-02-15" so a person can compare them with their own reading.
     */
    @Test
    @EnabledIfEnvironmentVariable(named = "HEAT_CHART", matches = ".+")
    void privateChart() {
        String[] b = System.getenv("HEAT_CHART").split(",");
        Chart c = P.charts().build(new BirthData("private", LocalDate.parse(b[0]), LocalTime.parse(b[1]), b[2],
                Double.parseDouble(b[3]), Double.parseDouble(b[4]), null));
        NatalReading nr = act.read(c);
        System.out.println("Lagna " + c.lagnaRashi());
        for (String d : System.getenv().getOrDefault("HEAT_DATES", "2009-06-15").split(",")) {
            Activation a = act.at(nr, Instant.parse(d + "T00:00:00Z"), true);
            System.out.println("== " + d + " " + a.running().stream().map(x -> x.lord().name()).toList()
                    + " " + a.relations().stream().map(r -> r.distance() + ":" + r.tone()).toList());
            IntStream.rangeClosed(1, 12).boxed()
                    .sorted(Comparator.comparingDouble((Integer h) -> -(a.house(h).dasha().activation() + 0.5 * a.house(h).transit().activation())))
                    .forEach(h -> System.out.printf("  H%-2d dasha %.2f heat %+.2f | transit %.2f heat %+.2f%n", h,
                            a.house(h).dasha().activation(), a.house(h).dasha().heat(),
                            a.house(h).transit().activation(), a.house(h).transit().heat()));
        }
    }
}
