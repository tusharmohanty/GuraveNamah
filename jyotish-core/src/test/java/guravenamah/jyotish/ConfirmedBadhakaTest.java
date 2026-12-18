package guravenamah.jyotish;

import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.Rashi;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static guravenamah.jyotish.ConfirmedTables.named;
import static guravenamah.jyotish.ConfirmedTables.table;
import static org.junit.jupiter.api.Assertions.assertEquals;

/** The badhaka signs agree with {@code confirmed/badhaka.md}. */
class ConfirmedBadhakaTest {

    @Test
    void signsAndDispositors() throws IOException {
        var rows = table("badhaka.md", "Lagna", "Badhaka", "Dispositor");
        assertEquals(Set.of(Rashi.values()), rows.stream().map(r -> named(Rashi.class, r.get(0))).collect(Collectors.toSet()));
        for (var r : rows) {
            Rashi badhaka = named(Rashi.class, r.get(0)).badhaka();
            assertEquals(named(Rashi.class, r.get(1)), badhaka, r.get(0));
            assertEquals(named(Graha.class, r.get(2)), badhaka.lord(), r.get(0));
        }
    }

    /** The rest follows from the chart. The source's example, p. 44: Cancer lagna, Jupiter in the badhaka sign. */
    @Test
    void dispositorAndPlanetsFollowFromTheChart() {
        Chart c = Charts.lagna(Rashi.CANCER, 27.6).put(Graha.JUPITER, Rashi.TAURUS, 15).put(Graha.VENUS, Rashi.SAGITTARIUS, 21).chart();
        Rashi badhaka = c.lagnaRashi().badhaka();
        assertEquals(Rashi.TAURUS, badhaka);
        assertEquals(11, c.houseOf(badhaka));
        assertEquals(List.of(Graha.JUPITER), c.bhava(c.houseOf(badhaka)).occupants());
        assertEquals(Graha.VENUS, badhaka.lord());
        assertEquals(6, c.houseOf(badhaka.lord()));
    }
}
