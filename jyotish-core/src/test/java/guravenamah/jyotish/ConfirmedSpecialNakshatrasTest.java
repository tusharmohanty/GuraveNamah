package guravenamah.jyotish;

import guravenamah.jyotish.model.SpecialNakshatra;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static guravenamah.jyotish.ConfirmedTables.named;
import static guravenamah.jyotish.ConfirmedTables.table;
import static org.junit.jupiter.api.Assertions.assertEquals;

/** The special nakshatras agree with {@code confirmed/special-nakshatras.md}. */
class ConfirmedSpecialNakshatrasTest {

    @Test
    void places() throws IOException {
        var rows = table("special-nakshatras.md", "No.", "Name", "Count of", "Shows");
        assertEquals(SpecialNakshatra.values().length, rows.size());
        for (var r : rows) {
            SpecialNakshatra s = named(SpecialNakshatra.class, r.get(1));
            assertEquals(Integer.parseInt(r.get(0)), s.number(), r.get(1));
            assertEquals(Integer.parseInt(r.get(2)), s.withAbhijit() ? 28 : 27, r.get(1));
            assertEquals(r.get(3), s.meaning(), r.get(1));
        }
    }
}
