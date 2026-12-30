package guravenamah.web;

import guravenamah.jyotish.matching.ChildEffect;
import guravenamah.jyotish.matching.Dominance;
import guravenamah.jyotish.matching.Manner;
import guravenamah.jyotish.matching.NadiEffect;
import guravenamah.jyotish.model.Gandanta;
import guravenamah.jyotish.model.CharaKarakas;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.House;
import guravenamah.jyotish.model.Karana;
import guravenamah.jyotish.model.Nadi;
import guravenamah.jyotish.model.NityaYoga;
import guravenamah.jyotish.model.Offering;
import guravenamah.jyotish.model.Rashi;
import guravenamah.jyotish.model.SpecialNakshatra;
import guravenamah.jyotish.model.Star;
import guravenamah.jyotish.model.Tara;
import guravenamah.jyotish.model.Tithi;
import guravenamah.jyotish.model.Vara;
import guravenamah.jyotish.model.Work;
import guravenamah.jyotish.pravesh.Choice;
import guravenamah.jyotish.special.Basis;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/** The web layer displays; it decides nothing (docs/architecture.md, "Layers"). */
class PresentationOnlyTest {

    /** The server asks ChartReader for answers. It may not reach the rule tables, the calculators or the scorer. */
    @Test
    void serverUsesNoRulesOrCalculators() throws IOException {
        Pattern engine = Pattern.compile("guravenamah\\.jyotish\\.(rules|calc|scoring|Parashari|activation\\.(DashaTransitActivation|AntardashaRules))");
        List<String> found = new ArrayList<>();
        try (Stream<Path> files = Files.walk(Path.of("src/main/java"))) {
            for (Path f : files.filter(x -> x.toString().endsWith(".java")).toList()) {
                for (String line : Files.readAllLines(f)) if (engine.matcher(line).find()) found.add(f.getFileName() + ": " + line.strip());
            }
        }
        assertEquals(List.of(), found);
    }

    /** A script that names no planet, sign, nakshatra, nadi, tara or effect cannot hold a rule about one. */
    @Test
    void pageScriptNamesNoPlanetSignOrNakshatra() throws IOException {
        String page = Files.readString(Path.of("src/main/resources/web/index.html"));
        String script = page.substring(page.lastIndexOf("<script>"), page.lastIndexOf("</script>"));
        List<String> found = new ArrayList<>();
        for (Graha g : Graha.values()) names(script, found, g.name(), g.western());
        for (Rashi r : Rashi.values()) names(script, found, r.name(), r.western(), r.sanskrit());
        for (Star s : Star.all()) names(script, found, s.name(), s.displayName());
        for (SpecialNakshatra s : SpecialNakshatra.values()) names(script, found, s.name(), s.displayName(), s.meaning());
        for (Basis b : Basis.values()) names(script, found, b.name(), b.text());
        for (Nadi n : Nadi.values()) names(script, found, n.name(), n.displayName());
        for (NadiEffect e : NadiEffect.values()) names(script, found, e.name(), e.text());
        for (Dominance d : Dominance.values()) names(script, found, d.name(), d.text());
        for (Work w : Work.values()) names(script, found, w.name(), w.author(), w.title());
        for (Tara t : Tara.values()) names(script, found, t.name(), t.displayName());
        for (Manner m : Manner.values()) names(script, found, m.name(), m.text());
        for (ChildEffect e : ChildEffect.values()) names(script, found, e.name(), e.text());
        for (Gandanta g : Gandanta.values()) names(script, found, g.name(), g.displayName());
        for (Offering o : Offering.values()) names(script, found, o.name(), o.displayName(), o.brings());
        for (House h : House.values()) names(script, found, h.signifies().stream()
                .filter(s -> !s.equals("family")).toArray(String[]::new));   // the page has a mode of that name
        for (NityaYoga y : NityaYoga.values()) names(script, found, y.name(), y.displayName());
        for (Karana k : Karana.values()) names(script, found, k.name(), k.displayName());
        for (CharaKarakas.Role r : CharaKarakas.Role.values()) names(script, found, r.name(), r.displayName());
        for (Tithi t : Tithi.values()) names(script, found, t.name(), t.displayName());
        for (Vara v : Vara.values()) names(script, found, v.name(), v.displayName(), v.sanskrit(), v.year());
        for (Choice c : Choice.values()) names(script, found, c.name(), c.text());
        assertEquals(List.of(), found);
    }

    private static void names(String script, List<String> found, String... names) {
        for (String n : names) if (Pattern.compile("\\b" + n + "\\b").matcher(script).find()) found.add(n);
    }
}
