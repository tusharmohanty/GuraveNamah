package guravenamah.jyotish;

import static guravenamah.jyotish.ConfirmedTables.named;
import static guravenamah.jyotish.ConfirmedTables.table;
import static org.junit.jupiter.api.Assertions.assertEquals;

import guravenamah.jyotish.model.Gandanta;
import guravenamah.jyotish.model.Longitude;
import guravenamah.jyotish.model.Nakshatra;
import guravenamah.jyotish.model.Rashi;
import java.io.IOException;
import java.util.Arrays;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

/** The gandanta zones agree with {@code confirmed/gandanta.md}, to the second of arc. */
class ConfirmedGandantaTest {
    private static final Pattern POSITION = Pattern.compile("(\\w+) (\\d+)°(\\d+)'(\\d+)\"");

    @Test
    void zones() throws IOException {
        var rows = table("gandanta.md", "Gandanta", "Ends", "Begins", "From", "To");
        assertEquals(Arrays.asList(Gandanta.values()), rows.stream().map(r -> named(Gandanta.class, r.get(0))).toList());
        for (var r : rows) {
            Gandanta g = named(Gandanta.class, r.get(0));
            assertEquals(named(Nakshatra.class, r.get(1)), g.ends(), g + " ends");
            assertEquals(named(Nakshatra.class, r.get(2)), g.begins(), g + " begins");
            Longitude from = position(r.get(3)), to = position(r.get(4));
            assertEquals(Optional.of(g), from.gandanta(), g + " from " + from);
            assertEquals(Optional.empty(), from.plus(-1 / 3600.0).gandanta(), g + " a second before " + from);
            assertEquals(Optional.empty(), to.gandanta(), g + " to " + to + ", which the zone leaves out");
            assertEquals(Optional.of(g), to.plus(-1 / 3600.0).gandanta(), g + " a second before " + to);
        }
    }

    private static Longitude position(String text) {
        Matcher m = POSITION.matcher(text);
        if (!m.matches()) throw new IllegalArgumentException(text);
        return Longitude.of(named(Rashi.class, m.group(1)), Integer.parseInt(m.group(2)), Integer.parseInt(m.group(3)), Integer.parseInt(m.group(4)));
    }
}
