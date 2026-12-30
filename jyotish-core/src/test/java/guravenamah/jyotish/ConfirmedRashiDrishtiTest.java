package guravenamah.jyotish;

import guravenamah.jyotish.drishti.DrishtiReading;
import guravenamah.jyotish.model.Aspect;
import guravenamah.jyotish.model.BirthData;
import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.Rashi;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

import static guravenamah.jyotish.ConfirmedTables.named;
import static guravenamah.jyotish.ConfirmedTables.table;
import static org.junit.jupiter.api.Assertions.*;

/** The aspects of the signs agree with {@code confirmed/rashi-drishti.md}. */
class ConfirmedRashiDrishtiTest {
    @Test
    void theSigns() throws IOException {
        var rows = table("rashi-drishti.md", "Sign", "Aspects");
        assertEquals(12, rows.size());
        for (var r : rows) {
            Rashi s = named(Rashi.class, r.get(0));
            Set<Rashi> want = Set.copyOf(Arrays.stream(r.get(1).split(", ")).map(x -> named(Rashi.class, x)).toList());
            assertEquals(want, Set.copyOf(s.aspects()), s.name());
            assertEquals(3, s.aspects().size());
            for (Rashi o : s.aspects()) assertTrue(o.aspects().contains(s), "they look at each other: " + s + ", " + o);
        }
    }

    @Test
    void aPlanetLooksWhereItsSignLooks() {
        Charts.loadNative();
        Parashari p = Parashari.standard();
        Chart c = p.charts().build(new BirthData(null, LocalDate.of(1985, 7, 5), LocalTime.of(10, 30), "Asia/Kolkata", 28.61, 77.21, null));
        List<DrishtiReading> all = DrishtiReading.all(p, c);
        assertEquals(List.of(Graha.values()), all.stream().map(DrishtiReading::from).toList());
        for (DrishtiReading d : all) {
            assertEquals(Set.copyOf(c.position(d.from()).rashi().aspects()), Set.copyOf(d.rashi().stream().map(h -> c.lagnaRashi().plus(h)).toList()));
        }
        // Saturn in Libra, the 3rd from Leo: full on the 3rd, 7th and 10th from him, and his sign on Aquarius, Taurus and Leo.
        DrishtiReading saturn = all.get(Graha.SATURN.ordinal());
        assertEquals(List.of(5, 9, 12), saturn.graha().stream().filter(Aspect::isFull).map(Aspect::house).toList());
        assertEquals(List.of(1, 7, 10), saturn.rashi());
    }
}
