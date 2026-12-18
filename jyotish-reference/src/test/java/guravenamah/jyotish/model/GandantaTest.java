package guravenamah.jyotish.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/** The three gandanta zones, to the second of arc. The table itself is checked by ConfirmedGandantaTest. */
class GandantaTest {

    private static Optional<Gandanta> at(Rashi r, int deg, int min, int sec) {
        return Longitude.of(r, deg, min, sec).gandanta();
    }

    @Test
    void eachJunctionEndsAWaterNakshatraAndBeginsAFireOne() {
        assertEquals(List.of(Nakshatra.REVATI, Nakshatra.ASHLESHA, Nakshatra.JYESHTHA),
                List.of(Gandanta.values()).stream().map(Gandanta::ends).toList());
        assertEquals(List.of(Nakshatra.ASHWINI, Nakshatra.MAGHA, Nakshatra.MULA),
                List.of(Gandanta.values()).stream().map(Gandanta::begins).toList());
        for (Gandanta g : Gandanta.values()) {
            assertEquals(Tattva.AGNI, g.junction().rashi().element(), g.name());
            assertEquals(Tattva.JALA, g.junction().plus(-1).rashi().element(), g.name());
            assertEquals(0.0, g.junction().degreeInSign(), 1e-12, g.name());
        }
    }

    /** 26'40" either side: the start of the zone is in it, its end is not. */
    @Test
    void edgesToTheSecond() {
        assertEquals(Optional.of(Gandanta.REVATI_ASHWINI), at(Rashi.ARIES, 0, 0, 0));
        assertEquals(Optional.of(Gandanta.REVATI_ASHWINI), at(Rashi.ARIES, 0, 26, 39));
        assertEquals(Optional.empty(), at(Rashi.ARIES, 0, 26, 40));
        assertEquals(Optional.empty(), at(Rashi.PISCES, 29, 33, 19));
        assertEquals(Optional.of(Gandanta.REVATI_ASHWINI), at(Rashi.PISCES, 29, 33, 20));
        assertEquals(Optional.of(Gandanta.REVATI_ASHWINI), at(Rashi.PISCES, 29, 59, 59));
        assertEquals(Optional.of(Gandanta.ASHLESHA_MAGHA), at(Rashi.CANCER, 29, 33, 20));
        assertEquals(Optional.of(Gandanta.ASHLESHA_MAGHA), at(Rashi.LEO, 0, 26, 39));
        assertEquals(Optional.empty(), at(Rashi.LEO, 0, 26, 40));
        assertEquals(Optional.of(Gandanta.JYESHTHA_MULA), at(Rashi.SCORPIO, 29, 33, 20));
        assertEquals(Optional.of(Gandanta.JYESHTHA_MULA), at(Rashi.SAGITTARIUS, 0, 26, 39));
        assertEquals(Optional.empty(), at(Rashi.SAGITTARIUS, 0, 26, 40));
        assertEquals(Optional.empty(), at(Rashi.TAURUS, 0, 0, 0), "the other sign boundaries are not gandanta");
        assertEquals(Optional.empty(), at(Rashi.ARIES, 13, 20, 0), "nor are the other nakshatra boundaries");
    }

    /** Every second of arc in the zodiac: each zone is 53'20", 3200", and nothing else is gandanta. */
    @Test
    void eachZoneIs53Minutes20Seconds() {
        Map<Gandanta, Integer> seconds = new EnumMap<>(Gandanta.class);
        for (int s = 0; s < 360 * 3600; s++) {
            new Longitude(s / 3600.0).gandanta().ifPresent(g -> seconds.merge(g, 1, Integer::sum));
        }
        for (Gandanta g : Gandanta.values()) assertEquals(3200, seconds.get(g), g.name());
    }

    @Test
    void aGhatikaIsASixtiethOfANakshatra() {
        assertEquals(13 / 60.0 + 20 / 3600.0, Gandanta.GHATIKA, 1e-12);
        assertEquals(26 / 60.0 + 40 / 3600.0, Gandanta.GHATIKAS * Gandanta.GHATIKA, 1e-12);
    }
}
