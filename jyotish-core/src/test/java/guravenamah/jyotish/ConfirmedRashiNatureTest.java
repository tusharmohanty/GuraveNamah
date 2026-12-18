package guravenamah.jyotish;

import guravenamah.jyotish.model.Rashi;
import guravenamah.jyotish.model.RashiNature;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import static guravenamah.jyotish.ConfirmedTables.named;
import static guravenamah.jyotish.ConfirmedTables.table;
import static org.junit.jupiter.api.Assertions.assertEquals;

/** The nature of the signs agrees with {@code confirmed/rashi-nature.md}. */
class ConfirmedRashiNatureTest {

    @Test
    void everySign() throws IOException {
        var rows = table("rashi-nature.md", "Sign", "Symbol", "Nature", "Weakness", "Signifies", "Rule or remedy");
        Set<Rashi> seen = EnumSet.noneOf(Rashi.class);
        for (var r : rows) {
            Rashi rashi = named(Rashi.class, r.get(0));
            seen.add(rashi);
            RashiNature n = rashi.nature();
            assertEquals(r.get(1), n.symbol(), r.get(0) + " symbol");
            assertEquals(points(r.get(2)), n.nature(), r.get(0) + " nature");
            assertEquals(points(r.get(3)), n.weaknesses(), r.get(0) + " weakness");
            assertEquals(points(r.get(4)), n.signifies(), r.get(0) + " signifies");
            assertEquals(points(r.get(5)), n.rulesAndRemedies(), r.get(0) + " rule or remedy");
        }
        assertEquals(12, rows.size());
        assertEquals(EnumSet.allOf(Rashi.class), seen);
    }

    /** A cell's points, split at semicolons. A dash or a blank cell has none. */
    private static List<String> points(String cell) {
        return cell.isEmpty() || cell.equals("—") ? List.of() : List.of(cell.split("; "));
    }
}
