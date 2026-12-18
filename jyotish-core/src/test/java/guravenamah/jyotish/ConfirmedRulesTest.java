package guravenamah.jyotish;

import guravenamah.jyotish.activation.DashaTransitActivation;
import guravenamah.jyotish.calc.impl.ParashariNaturalNatureCalculator;
import guravenamah.jyotish.model.Conventions;
import guravenamah.jyotish.model.Dignity;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.Lordship.FunctionalNature;
import guravenamah.jyotish.model.Rashi;
import guravenamah.jyotish.rules.AspectRules;
import guravenamah.jyotish.rules.DignityRules;
import guravenamah.jyotish.rules.FunctionalNatureRules;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.EnumMap;
import java.util.Map;

import static guravenamah.jyotish.ConfirmedTables.named;
import static guravenamah.jyotish.ConfirmedTables.table;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The code agrees with the owner's confirmed rules in {@code confirmed/}. Each test reads a file's table, so a file
 * and the code cannot drift apart without the build failing.
 */
class ConfirmedRulesTest {
    @Test
    void lordsOfTheSigns() throws IOException {
        var rows = table("lordship.md", "Sign", "Lords");
        assertEquals(12, rows.size());
        for (var r : rows) {
            Rashi sign = named(Rashi.class, r.get(0));
            List<Graha> lords = Arrays.stream(r.get(1).split(",")).map(s -> named(Graha.class, s)).toList();
            assertEquals(lords, sign.lords(), sign.name());
            assertEquals(lords.get(0), sign.lord(), sign.name() + " primary lord");
        }
    }

    @Test
    void nodeAspects() throws IOException {
        for (var r : table("aspects.md", "Graha", "Full aspects")) {
            Graha g = named(Graha.class, r.get(0));
            List<Integer> full = Arrays.stream(r.get(1).split(",")).map(s -> Integer.parseInt(s.strip())).toList();
            for (int d = 1; d <= 12; d++) {
                assertEquals(full.contains(d) ? 1.0 : 0.0, AspectRules.strength(g, d, Conventions.PROJECT), 1e-9,
                        g + " on the house " + d + " from it");
            }
        }
    }

    @Test
    void nodeDignities() throws IOException {
        Conventions c = Conventions.PROJECT;
        for (var r : table("node-dignities.md", "Graha", "Exalted", "Debilitated", "Moolatrikona", "Own sign")) {
            Graha g = named(Graha.class, r.get(0));
            DignityRules.Exaltation ex = DignityRules.exaltation(g, c);
            assertEquals(named(Rashi.class, r.get(1)), ex.sign(), g + " exaltation");
            assertEquals(named(Rashi.class, r.get(2)), ex.debilitationSign(), g + " debilitation");
            DignityRules.Moolatrikona mt = DignityRules.moolatrikona(g, c);
            assertEquals(named(Rashi.class, r.get(3)), mt == null ? null : mt.sign(), g + " moolatrikona");
            for (String own : r.get(4).split(",")) assertTrue(named(Rashi.class, own).lords().contains(g), g + " owns " + own);
        }
    }

    @Test
    void dignityIsStrength() throws IOException {
        Map<Dignity, Double> points = new EnumMap<>(Dignity.class);
        for (var r : table("dignity-and-strength.md", "Dignity", "Points")) {
            points.put(named(Dignity.class, r.get(0)), Double.parseDouble(r.get(1)));
        }
        // Only the dignities in the table add strength.
        for (Dignity d : Dignity.values()) {
            assertEquals(points.getOrDefault(d, 0.0), DashaTransitActivation.dignityPoints(d), 1e-9, d.name());
        }
    }

    @Test
    void naturalAndFunctionalNature() throws IOException {
        var natural = new ParashariNaturalNatureCalculator(Conventions.PROJECT);
        var scorer = new guravenamah.jyotish.scoring.FiveLayerScorer(Parashari.standard());
        for (var r : table("functional-nature.md", "Lagna", "Graha", "Natural", "Functional", "In the model")) {
            Rashi lagna = named(Rashi.class, r.get(0));
            Graha g = named(Graha.class, r.get(1));
            assertEquals(r.get(2).equals("benefic"), natural.isBenefic(Charts.lagna(lagna, 15).chart(), g),
                    g + " natural nature");
            assertEquals(named(FunctionalNature.class, r.get(3)), FunctionalNatureRules.verdict(lagna, g),
                    g + " functional nature for " + lagna);
            // The nature the model applies: a yogakaraka counts as a benefic.
            assertEquals(r.get(4).equals("benefic"), scorer.sign(Charts.lagna(lagna, 15).chart(), g) > 0,
                    g + " nature in the model for " + lagna);
        }
    }
}
