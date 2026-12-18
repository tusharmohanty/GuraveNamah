package guravenamah.jyotish;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Gandanta;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.Nakshatra;
import guravenamah.jyotish.model.Pada;
import guravenamah.jyotish.model.Rashi;
import guravenamah.jyotish.pada.PadaReading;
import guravenamah.jyotish.pada.PadaReading.Point;
import java.util.List;
import org.junit.jupiter.api.Test;

class PadaReadingTest {

    @Test
    void marksTheLagnaAndEachGraha() {
        Chart c = Charts.lagna(Rashi.TAURUS, 15).put(Graha.MOON, Rashi.PISCES, 29.8).put(Graha.MARS, Rashi.LEO, 0.3)
                .put(Graha.SATURN, Rashi.LIBRA, 8).put(Graha.KETU, Rashi.SAGITTARIUS, 0.5).put(Graha.JUPITER, Rashi.CANCER, 8).chart();
        PadaReading r = PadaReading.of(c);
        // The 5th navamsa of Taurus is both vargottama and Pushkara.
        assertEquals(new Point(new Pada(Nakshatra.ROHINI, 2), true, true, null), r.lagna());
        assertEquals(new Point(new Pada(Nakshatra.REVATI, 4), true, false, Gandanta.REVATI_ASHWINI), r.grahas().get(Graha.MOON));
        assertEquals(new Point(new Pada(Nakshatra.MAGHA, 1), false, false, Gandanta.ASHLESHA_MAGHA), r.grahas().get(Graha.MARS));
        assertEquals(new Point(new Pada(Nakshatra.SWATI, 1), false, false, null), r.grahas().get(Graha.SATURN));
        // 0°30' is past the 26'40" of the zone, though still in the first pada of Mula.
        assertEquals(new Point(new Pada(Nakshatra.MULA, 1), false, false, null), r.grahas().get(Graha.KETU));
        // The 3rd navamsa of Cancer, a water sign: Pushkara only.
        assertEquals(new Point(new Pada(Nakshatra.PUSHYA, 2), false, true, null), r.grahas().get(Graha.JUPITER));
        assertEquals(List.of(Graha.values()), List.copyOf(r.grahas().keySet()), "every graha, in order");
    }

    @Test
    void citesEachRule() {
        assertEquals("confirmed/nakshatras.md", PadaReading.VARGOTTAMA.rule());
        assertEquals("confirmed/nakshatras.md", PadaReading.PUSHKARA.rule());
        assertTrue(PadaReading.PUSHKARA.note().contains("water signs"));
        assertEquals("confirmed/gandanta.md", PadaReading.GANDANTA.rule());
        assertTrue(PadaReading.GANDANTA.note().contains("26'40\""));
        assertNull(PadaReading.VARGOTTAMA.note());
        assertFalse(PadaReading.of(Charts.lagna(Rashi.ARIES, 10).chart()).lagna().vargottama());
    }
}
