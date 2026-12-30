package guravenamah.jyotish;

import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.Vara;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static guravenamah.jyotish.ConfirmedTables.named;
import static guravenamah.jyotish.ConfirmedTables.table;
import static org.junit.jupiter.api.Assertions.assertEquals;

/** The speed order and the weekday lords agree with {@code confirmed/vara-hora.md}. */
class ConfirmedVaraHoraTest {

    @Test
    void speedOrder() throws IOException {
        var rows = table("vara-hora.md", "Speed", "Graha");
        assertEquals(Graha.BY_SPEED.size(), rows.size());
        for (var r : rows) {
            assertEquals(named(Graha.class, r.get(1)), Graha.BY_SPEED.get(Integer.parseInt(r.get(0)) - 1), r.get(1));
        }
    }

    @Test
    void weekdays() throws IOException {
        var rows = table("vara-hora.md", "Day", "Vara", "Lord");
        assertEquals(List.of(Vara.values()), rows.stream().map(r -> named(Vara.class, r.get(0))).toList());
        for (var r : rows) {
            Vara v = named(Vara.class, r.get(0));
            assertEquals(r.get(1), v.sanskrit(), r.get(0));
            assertEquals(named(Graha.class, r.get(2)), v.lord(), r.get(0));
        }
    }
}
