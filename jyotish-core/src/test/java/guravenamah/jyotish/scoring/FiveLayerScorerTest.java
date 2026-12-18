package guravenamah.jyotish.scoring;

import guravenamah.jyotish.Charts;
import guravenamah.jyotish.Parashari;
import guravenamah.jyotish.model.BirthData;
import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.Rashi;
import guravenamah.jyotish.model.Yogas;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;

import static guravenamah.jyotish.model.Graha.*;
import static org.junit.jupiter.api.Assertions.*;

class FiveLayerScorerTest {
    static final Parashari P = Parashari.standard();
    static final FiveLayerScorer S = new FiveLayerScorer(P);

    @BeforeAll
    static void init() {
        Charts.loadNative();
    }

    @Test
    void functionalScores() {
        // Taurus lagna (model doc's worked example): Saturn yogakaraka +1, Jupiter malefic -0.75 (BPHS 34.23-24).
        Chart taurus = Charts.lagna(Rashi.TAURUS, 15).chart();
        assertEquals(1.0, S.functional(taurus, SATURN));
        assertEquals(1.0, S.sign(taurus, SATURN));    // yogakaraka counts as a benefic in Q
        assertEquals(-1.0, S.sign(taurus, MARS));
        // Aspect direction blends natural and functional nature: Jupiter for Taurus (+1, -0.75) gives +0.125.
        var f = new java.util.EnumMap<Graha, Double>(Graha.class);
        for (Graha g : Graha.values()) f.put(g, S.functional(taurus, g));
        assertEquals(0.125, S.influence(taurus, JUPITER, f), 1e-12);
        assertEquals(1.0, S.influence(taurus, SATURN, f), 1e-12);
        assertEquals(-0.75, S.functional(taurus, JUPITER));
        // Aries lagna, Moon (4th lord) is not named in the Aries verses: kendradhipati by grade if benefic.
        Chart aries = Charts.lagna(Rashi.ARIES, 1).put(SUN, Rashi.ARIES, 1).put(MOON, Rashi.LIBRA, 1).chart();
        boolean moonBenefic = P.nature().isBenefic(aries, MOON);
        assertTrue(moonBenefic);   // 180° from the Sun
        assertEquals(-0.25 * 0.4 * 0.8, S.functional(aries, MOON), 1e-12);
        assertEquals(0.0, S.functional(aries, RAHU));
    }

    @Test
    void occupiedHouse() {
        assertEquals(1, FiveLayerScorer.occupied(10, 0.5));
        assertEquals(-1, FiveLayerScorer.occupied(8, 0.5));
        assertEquals(1, FiveLayerScorer.occupied(8, -0.75));   // viparita reading
        assertEquals(0, FiveLayerScorer.occupied(3, 1));
    }

    @Test
    void fullChartInRange() {
        Chart c = P.charts().build(new BirthData("Pindayu example", LocalDate.of(1944, 5, 21), LocalTime.of(19, 1, 15),
                "Asia/Kolkata", 13 + 40 / 60.0, 79 + 20 / 60.0, "13N40 79E20"));
        ChartScore s = S.score(c);
        assertEquals(9, s.planets().size());
        assertEquals(12, s.houses().size());
        System.out.println("graha      Nn    Ps     K     c    Sc     E    kt   phi     I     f     h     O      R");
        for (Graha g : Graha.values()) {
            PlanetScore x = s.planets().get(g);
            System.out.printf("%-8s %5.2f %5.2f %5.2f %5.2f %5.2f %5.2f %5.2f %5.2f %5.2f %5.2f %5.2f %5.2f %6.2f%n",
                    g, x.nn(), x.ps(), x.k(), x.c(), x.sc(), x.e(), x.kt(), x.phi(), x.i(), x.f(), x.h(), x.o(), x.r());
            assertTrue(x.nn() >= 0 && x.nn() <= 1);
            assertTrue(x.ps() >= 0 && x.ps() <= 1);
            assertTrue(x.c() >= 0.5 && x.c() <= 1);
            assertTrue(x.sc() >= -1 && x.sc() <= 1);
            assertTrue(x.e() >= 0 && x.e() <= 1.25);
            assertTrue(Math.abs(x.r()) <= 1.25);
        }
        // Nodes carry their dispositor's capacity.
        assertEquals(s.planets().get(c.position(RAHU).rashi().lord()).k(), s.planets().get(RAHU).k(), 1e-12);
        System.out.println("house lord        L     Q     V     T     C    Hs");
        for (HouseScore h : s.houses()) {
            System.out.printf("%5d %-8s %5.2f %5.2f %5.2f %5.2f %5.2f %5.2f%n", h.house(), h.lord(), h.l(), h.q(), h.v(),
                    h.t(), h.c(), h.hs());
            assertTrue(Math.abs(h.hs()) <= 1.25, "house " + h.house());
        }
    }

    /** A public moment with Libra rising and Jupiter exalted in Cancer, the 10th: Hamsa, with Jupiter as 3rd/6th lord. */
    static Chart libraWithExaltedJupiter() {
        for (int m = 0; m < 24 * 60; m += 10) {
            Chart c = P.charts().build(new BirthData("Libra test", LocalDate.of(2014, 8, 15), LocalTime.of(m / 60, m % 60),
                    "Asia/Kolkata", 28.61, 77.21, "Delhi"));
            if (c.lagnaRashi() == Rashi.LIBRA && c.lagna().degreeInSign() > 5 && c.lagna().degreeInSign() < 25) return c;
        }
        throw new IllegalStateException("no Libra lagna");
    }

    @Test
    void exaltedFunctionalMaleficDeliversStrongly() {
        Chart c = libraWithExaltedJupiter();
        assertEquals(Rashi.CANCER, c.position(JUPITER).rashi());
        ChartScore s = S.score(c);
        PlanetScore j = s.planets().get(JUPITER);
        assertEquals(-0.75, j.f());
        assertEquals(Yogas.MahapurushaName.HAMSA, j.mahapurusha());
        // Strong capacity, negative direction of his own (O). Venus joins him in Cancer that day; as Libra's lagna lord she
        // is a functional benefic (confirmed/functional-nature.md), so her company lifts R to about zero.
        assertTrue(j.e() > 0.5, "E " + j.e());
        assertTrue(j.o() < 0, "O " + j.o());
        assertTrue(j.r() < 0.1, "R " + j.r());
        // The 6th house: its lord's capacity shows as strength, separate from hs.
        HouseScore sixth = s.house(6);
        assertEquals(JUPITER, sixth.lord());
        assertEquals(j.e(), sixth.strength());
        // Q averages occupants and full aspects only.
        double q = 0;
        int n = 0;
        for (Graha o : c.bhava(6).occupants()) if (o != JUPITER) { q += S.sign(c, o) * s.planets().get(o).e(); n++; }
        for (var a : P.aspects().aspectsOnHouse(c, 6)) if (a.isFull()) { q += S.sign(c, a.from()) * s.planets().get(a.from()).e(); n++; }
        assertEquals(n == 0 ? 0 : FiveLayerScorer.clip(q / n), sixth.q(), 1e-12);
        System.out.printf("Jupiter for Libra: E %.2f R %.2f; house 6 hs %.2f strength %.2f%n", j.e(), j.r(), sixth.hs(), sixth.strength());
    }
}
