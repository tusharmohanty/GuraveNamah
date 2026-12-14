package guravenamah.jyotish;

import guravenamah.jyotish.matching.Dominance;
import guravenamah.jyotish.matching.NadiEffect;
import guravenamah.jyotish.matching.NadiMatch;
import guravenamah.jyotish.model.Nadi;
import guravenamah.jyotish.model.Nakshatra;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static guravenamah.jyotish.ConfirmedTables.named;
import static guravenamah.jyotish.ConfirmedTables.table;
import static org.junit.jupiter.api.Assertions.assertEquals;

/** The nadi dosha of a couple agrees with {@code confirmed/nadi-dosha.md}. */
class ConfirmedNadiDoshaTest {

    @Test
    void sharedNadi() throws IOException {
        var rows = table("nadi-dosha.md", "Shared nadi", "Who dominates", "Effect on the couple");
        assertEquals(Nadi.values().length, rows.size());
        for (var r : rows) {
            List<Nakshatra> sharing = Nakshatra.in(named(Nadi.class, r.get(0)));
            NadiMatch m = new NadiMatch(sharing.get(0), sharing.get(1));
            assertEquals(named(Dominance.class, r.get(1)), m.dominance(), r.get(0));
            assertEquals(List.of(r.get(2).split("; ")), m.effects().stream().map(NadiEffect::text).toList(), r.get(0));
        }
    }
}
