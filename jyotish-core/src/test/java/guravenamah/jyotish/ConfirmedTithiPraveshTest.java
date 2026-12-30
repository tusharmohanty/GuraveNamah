package guravenamah.jyotish;

import guravenamah.jyotish.model.Longitude;
import guravenamah.jyotish.model.Offering;
import guravenamah.jyotish.model.Vara;
import guravenamah.jyotish.pravesh.Choice;
import guravenamah.jyotish.pravesh.TithiPravesh;
import guravenamah.jyotish.pravesh.TithiPravesh.Return;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static guravenamah.jyotish.ConfirmedTables.named;
import static guravenamah.jyotish.ConfirmedTables.table;
import static org.junit.jupiter.api.Assertions.assertEquals;

/** The return taken for a year agrees with {@code confirmed/tithi-pravesh.md}. */
class ConfirmedTithiPraveshTest {
    /** The birth Sun, at 20° of the third sign. */
    static final Longitude SUN = new Longitude(80);

    private static Return at(double jd, double sun) {
        return new Return(jd, new Longitude(sun));
    }

    @Test
    void whichReturnIsTaken() throws IOException {
        for (var r : table("tithi-pravesh.md", "Returns in the birth sign", "Taken", "Choice")) {
            int inSign = Integer.parseInt(r.get(0));
            Return first = at(1, inSign == 2 ? 60.5 : 59.5), second = at(2, inSign == 0 ? 90.5 : 89);
            TithiPravesh p = TithiPravesh.choose(1, SUN, List.of(first, second));
            assertEquals(named(Choice.class, r.get(2)), p.choice());
            assertEquals(second, p.chosen());
            assertEquals(inSign == 2 ? List.of(first) : List.of(), p.others());
        }
    }

    @Test
    void theOfferings() throws IOException {
        var rows = table("tithi-pravesh.md", "Offering", "Shown as", "Brings");
        assertEquals(List.of(Offering.values()), rows.stream().map(r -> named(Offering.class, r.get(0))).toList());
        for (var r : rows) {
            Offering o = named(Offering.class, r.get(0));
            assertEquals(r.get(1), o.displayName());
            assertEquals(r.get(2), o.brings());
        }
    }

    @Test
    void theWeekdays() throws IOException {
        var rows = table("tithi-pravesh.md", "Weekday", "The year");
        assertEquals(List.of(Vara.values()), rows.stream().map(r -> named(Vara.class, r.get(0))).toList());
        for (var r : rows) assertEquals(r.get(1), named(Vara.class, r.get(0)).year());
    }

    /** One in the birth sign is taken even when another, outside it, is closer in degrees. */
    @Test
    void theSignComesBeforeTheDegree() {
        Longitude sun = new Longitude(89);
        assertEquals(1, TithiPravesh.choose(1, sun, List.of(at(1, 61.5), at(2, 90.5))).jd());
    }
}
