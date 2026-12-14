package guravenamah.jyotish;

import guravenamah.jyotish.matching.TaraRelation;
import guravenamah.jyotish.matching.Tone;
import guravenamah.jyotish.model.Nakshatra;
import guravenamah.jyotish.model.Navatara;
import guravenamah.jyotish.model.Tara;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static guravenamah.jyotish.ConfirmedTables.named;
import static guravenamah.jyotish.ConfirmedTables.table;
import static org.junit.jupiter.api.Assertions.assertEquals;

/** The readings between relatives agree with {@code confirmed/relatives-tara.md}. */
class ConfirmedRelativesTaraTest {

    @Test
    void readings() throws IOException {
        var rows = table("relatives-tara.md", "Tara of the relative", "Manner", "Tone", "If the relative is a child");
        assertEquals(Tara.values().length, rows.size());
        for (var r : rows) {
            Tara tara = named(Tara.class, r.get(0));
            for (Nakshatra to : new Navatara(Nakshatra.HASTA).nakshatras(tara)) {
                TaraRelation child = new TaraRelation(Nakshatra.HASTA, to, true);
                assertEquals(tara, child.tara());
                assertEquals(r.get(1), child.manner().text(), r.get(0));
                assertEquals(named(Tone.class, r.get(2)), child.tone(), r.get(0));
                assertEquals(r.get(3), child.childEffect().text(), r.get(0));
            }
        }
    }
}
