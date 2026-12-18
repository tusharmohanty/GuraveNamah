package guravenamah.jyotish;

import guravenamah.jyotish.calc.impl.ParashariVargaCalculator;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.Longitude;
import guravenamah.jyotish.model.Nadi;
import guravenamah.jyotish.model.Nakshatra;
import guravenamah.jyotish.model.Pada;
import guravenamah.jyotish.model.Purushartha;
import guravenamah.jyotish.model.Rashi;
import guravenamah.jyotish.model.Tattva;
import guravenamah.jyotish.model.Varga;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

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
                Longitude mid = new Longitude(p.start() + Pada.SPAN / 2);
                assertEquals(ParashariVargaCalculator.sign(mid, Varga.D9), p.navamsa(), p + " navamsa");
                // The strength model and the yogas test vargottama on the navamsa chart: the same answer.
                assertEquals(ParashariVargaCalculator.sign(mid, Varga.D9) == mid.rashi(), p.vargottama(), p + " vargottama");
            }
        }
        var vargottama = table("nakshatras.md", "Sign", "Nakshatra", "Pada", "Navamsa of the sign");
        List<Pada> listed = new ArrayList<>();
        for (var r : vargottama) {
            Pada p = new Pada(named(Nakshatra.class, r.get(1)), Integer.parseInt(r.get(2)));
            assertEquals(named(Rashi.class, r.get(0)), p.rashi(), p + " sign");
            int ninth = (int) Math.round((p.start() - p.rashi().ordinal() * 30.0) / Pada.SPAN) + 1;
            assertEquals(r.get(3), ninth + (ninth == 1 ? "st" : "th"), p + " navamsa of the sign");
            listed.add(p);
        }
        List<Pada> all = new ArrayList<>();
        for (Nakshatra n : Nakshatra.values()) for (Pada p : n.padas()) if (p.vargottama()) all.add(p);
        assertEquals(all, listed);
    }

    @Test
    void pushkaraNavamsas() throws IOException {
        List<Pada> listed = new ArrayList<>();
        for (var r : table("nakshatras.md", "Sign", "Element", "Navamsa of the sign", "Navamsa sign", "Nakshatra", "Pada")) {
            Pada p = new Pada(named(Nakshatra.class, r.get(4)), Integer.parseInt(r.get(5)));
            assertEquals(named(Rashi.class, r.get(0)), p.rashi(), p + " sign");
            assertEquals(r.get(1), p.rashi().element().western(), p + " element");
            assertEquals(r.get(2), ordinal(p.numberInSign()), p + " navamsa of the sign");
            assertEquals(named(Rashi.class, r.get(3)), p.navamsa(), p + " navamsa sign");
            listed.add(p);
        }
        List<Pada> all = new ArrayList<>();
        for (Nakshatra n : Nakshatra.values()) for (Pada p : n.padas()) if (p.pushkara()) all.add(p);
        assertEquals(all, listed);
    }

    private static String ordinal(int n) {
        return n + switch (n) { case 1 -> "st"; case 2 -> "nd"; case 3 -> "rd"; default -> "th"; };
    }
}
