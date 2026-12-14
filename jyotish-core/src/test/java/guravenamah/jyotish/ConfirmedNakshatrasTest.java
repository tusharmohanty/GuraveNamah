package guravenamah.jyotish;

import guravenamah.jyotish.calc.impl.ParashariVargaCalculator;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.Longitude;
import guravenamah.jyotish.model.Nadi;
import guravenamah.jyotish.model.Nakshatra;
import guravenamah.jyotish.model.Pada;
import guravenamah.jyotish.model.Purushartha;
import guravenamah.jyotish.model.Tattva;
import guravenamah.jyotish.model.Varga;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static guravenamah.jyotish.ConfirmedTables.named;
import static guravenamah.jyotish.ConfirmedTables.table;
import static org.junit.jupiter.api.Assertions.assertEquals;

/** The nakshatra reference agrees with {@code confirmed/nakshatras.md}. */
class ConfirmedNakshatrasTest {

    @Test
    void nakshatras() throws IOException {
        var rows = table("nakshatras.md", "No.", "Nakshatra", "Lord", "Nadi", "Tattva");
        assertEquals(27, rows.size());
        for (var r : rows) {
            Nakshatra n = named(Nakshatra.class, r.get(1));
            assertEquals(Integer.parseInt(r.get(0)), n.number(), n.name());
            assertEquals(named(Graha.class, r.get(2)), n.lord(), n + " lord");
            assertEquals(named(Nadi.class, r.get(3)), n.nadi(), n + " nadi");
            assertEquals(named(Tattva.class, r.get(4)), n.tattva(), n + " tattva");
        }
        var padas = table("nakshatras.md", "Pada", "Aim");
        assertEquals(4, padas.size());
        for (Nakshatra n : Nakshatra.values()) {
            for (var r : padas) {
                Pada p = new Pada(n, Integer.parseInt(r.get(0)));
                assertEquals(named(Purushartha.class, r.get(1)), p.aim(), p + " aim");
                // A pada is a navamsa: the D9 calculator gives the same sign.
                assertEquals(ParashariVargaCalculator.sign(new Longitude(p.start() + Pada.SPAN / 2), Varga.D9), p.navamsa(), p + " navamsa");
            }
        }
    }
}
