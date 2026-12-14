package guravenamah.jyotish.activation;

import guravenamah.jyotish.Charts;
import guravenamah.jyotish.Parashari;
import guravenamah.jyotish.model.BirthData;
import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Dasa;
import guravenamah.jyotish.model.Dignity;
import guravenamah.jyotish.model.Graha;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import static guravenamah.jyotish.model.Graha.*;
import static org.junit.jupiter.api.Assertions.*;

class AntardashaRulesTest {
    static final Parashari P = Parashari.standard();
    static DashaTransitActivation act;

    @BeforeAll
    static void init() {
        Charts.loadNative();
        act = new DashaTransitActivation(P);
    }

    /** Public book charts: Santhanam's Pindayu and Adhana examples. */
    static List<Chart> charts() {
        return List.of(
                P.charts().build(new BirthData("Pindayu example", LocalDate.of(1944, 5, 21), LocalTime.of(19, 1, 15),
                        "Asia/Kolkata", 13.6667, 79.3333, null)),
                P.charts().build(new BirthData("Adhana example", LocalDate.of(1984, 2, 17), LocalTime.of(22, 35),
                        "Asia/Kolkata", 28.6139, 77.2090, null)));
    }

    @Test
    void everyAntardashaOfJupiterAndSaturnHasItsVerses() {
        for (Graha md : List.of(JUPITER, SATURN)) {
            Set<Graha> covered = EnumSet.noneOf(Graha.class);
            for (AntardashaRules.Rule r : AntardashaRules.RULES) {
                assertTrue(r.verses().matches("5[67]\\.\\d+(-\\d+)?"), r.verses());
                assertFalse(r.themes().isEmpty(), r.verses());
                assertFalse(r.when().isBlank(), r.verses());
                for (AntardashaRules.Theme t : r.themes()) for (int h : t.houses) assertTrue(h >= 1 && h <= 12);
                if (r.dasha() == md) covered.add(r.antar());
            }
            assertEquals(EnumSet.allOf(Graha.class), covered, "antardashas with rules in the dasha of " + md);
        }
    }

    @Test
    void conditionsReadTheChart() {
        for (Chart c : charts()) {
            NatalReading nr = act.read(c);
            for (Graha md : List.of(JUPITER, SATURN)) {
                for (Graha ad : Graha.values()) {
                    AntardashaRules.Ctx x = new AntardashaRules.Ctx(P, nr, md, ad);
                    List<AntardashaRules.Rule> m = AntardashaRules.matching(x);
                    assertTrue(m.stream().allMatch(r -> r.dasha() == md && r.antar() == ad));
                }
            }
            // BPHS 57.55-57, read independently: Mars exalted, in its own sign, or with the lagna lord or Saturn.
            Dignity d = P.dignity().dignity(c, MARS);
            var mars = c.position(MARS).rashi();
            boolean expected = d == Dignity.EXALTED || d == Dignity.OWN_SIGN || d == Dignity.MOOLATRIKONA
                    || mars == c.position(c.lagnaRashi().lord()).rashi() && c.lagnaRashi().lord() != MARS
                    || mars == c.position(SATURN).rashi();
            boolean matched = AntardashaRules.matching(new AntardashaRules.Ctx(P, nr, SATURN, MARS)).stream()
                    .anyMatch(r -> r.verses().equals("57.55-57"));
            assertEquals(expected, matched, c.birthData().name());
        }
    }

    /**
     * A good verse that holds only on the lord's dignity gives strength, toned by the lord's nature, not BPHS's good
     * tone (confirmed/dignity-and-strength.md).
     */
    /** {@code confirmed/education.md}: learning is read from the houses its table gives. */
    @Test
    void learningHouses() throws IOException {
        String row = Files.readAllLines(Path.of("..", "confirmed", "education.md")).stream().map(String::strip)
                .filter(l -> l.startsWith("| Learning |")).findFirst().orElseThrow();
        int[] houses = Arrays.stream(row.split("\\|")[2].split(",")).map(String::strip)
                .mapToInt(Integer::parseInt).toArray();
        assertArrayEquals(houses, AntardashaRules.Theme.LEARNING.houses);
    }

    @Test
    void dignityAloneIsStrength() {
        boolean found = false;
        for (Chart c : charts()) {
            NatalReading nr = act.read(c);
            for (Graha md : List.of(JUPITER, SATURN)) {
                for (Graha ad : Graha.values()) {
                    AntardashaRules.Ctx x = new AntardashaRules.Ctx(P, nr, md, ad);
                    for (AntardashaRules.Rule r : AntardashaRules.matching(x)) {
                        if (!AntardashaRules.onDignityAlone(r, x)) continue;
                        found |= r.good();
                        Dignity d = P.dignity().dignity(c, ad);
                        assertTrue(d == Dignity.EXALTED || d == Dignity.OWN_SIGN || d == Dignity.MOOLATRIKONA
                                || x.ownOrExaltedNavamsa(), r.verses() + " holds on dignity alone without one");
                    }
                }
            }
        }
        assertTrue(found, "a book chart has a good verse that holds on dignity alone");
        AntardashaRules.Rule good = AntardashaRules.RULES.stream().filter(AntardashaRules.Rule::good).findFirst()
                .orElseThrow();
        AntardashaRules.Rule bad = AntardashaRules.RULES.stream().filter(r -> !r.good()).findFirst().orElseThrow();
        assertEquals(0.4, DashaTransitActivation.verseTone(good, true, 0.4), 1e-12);
        assertEquals(-1, DashaTransitActivation.verseTone(good, false, 0.4), 1e-12);
        assertEquals(1, DashaTransitActivation.verseTone(bad, false, 0.4), 1e-12);
    }

    /** In an antardasha of Jupiter's or Saturn's dasha whose lord meets a verse, the verse shows among the reasons. */
    @Test
    void versesShowInTheReasons() {
        Chart c = charts().get(0);
        NatalReading nr = act.read(c);
        double jd = c.julianDayUt();
        int found = 0;
        for (int m = 0; m < 12 * 110 && found < 3; m++) {
            double at = jd + m * 30.4375;
            List<Dasa> run = nr.dasha().runningAt(at);
            if (run.size() < 2 || (run.get(0).lord() != JUPITER && run.get(0).lord() != SATURN)) continue;
            var rules = AntardashaRules.matching(new AntardashaRules.Ctx(P, nr, run.get(0).lord(), run.get(1).lord()));
            var whole = rules.stream().filter(r -> r.part() == AntardashaRules.Part.WHOLE).findFirst();
            if (whole.isEmpty()) continue;
            Activation a = act.at(nr, Instant.ofEpochMilli((long) ((at - 2440587.5) * 86400000L)), true);
            String prefix = "BPHS " + whole.get().verses() + ": AD " + DashaTransitActivation.name(run.get(1).lord());
            assertTrue(a.houses().stream().flatMap(h -> h.dasha().why().stream()).anyMatch(r -> r.text().startsWith(prefix)),
                    prefix);
            found++;
        }
        assertTrue(found > 0, "the example chart runs Jupiter's or Saturn's dasha within 110 years");
    }
}
