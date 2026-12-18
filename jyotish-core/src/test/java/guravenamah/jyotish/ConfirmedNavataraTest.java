package guravenamah.jyotish;

import guravenamah.jyotish.model.Tara;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static guravenamah.jyotish.ConfirmedTables.named;
import static guravenamah.jyotish.ConfirmedTables.table;
import static org.junit.jupiter.api.Assertions.assertEquals;

/** The nine taras agree with {@code confirmed/navatara.md}. */
class ConfirmedNavataraTest {

    @Test
    void taras() throws IOException {
        var rows = table("navatara.md", "No.", "Tara", "Stands for");
        assertEquals(Tara.values().length, rows.size());
        for (var r : rows) {
            Tara t = named(Tara.class, r.get(1));
            assertEquals(Integer.parseInt(r.get(0)), t.number(), r.get(1));
            assertEquals(r.get(2), t.meaning(), r.get(1));
        }
    }
}
