package guravenamah.jyotish;

import guravenamah.jyotish.model.Abhijit;
import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.Nakshatra;
import guravenamah.jyotish.model.Rashi;
import guravenamah.jyotish.model.SpecialNakshatra;
import guravenamah.jyotish.model.Star;
import guravenamah.jyotish.special.Basis;
import guravenamah.jyotish.special.SpecialReading;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ChartSpecialNakshatrasTest {

    /** The lagna in Revati and the Moon in Jyeshtha: the source reads Desha as Purva Phalguni and Ashwini (p. 51). */
    @Test
    void countedFromTheLagnaAndFromTheMoon() {
        Chart c = Charts.lagna(Rashi.PISCES, 20).put(Graha.MOON, Rashi.SCORPIO, 25).put(Graha.MARS, Rashi.LEO, 20)
                .put(Graha.SATURN, Rashi.LEO, 14).chart();
        Star fromLagna = c.lagnaSpecialNakshatras().star(SpecialNakshatra.DESHA), fromMoon = c.janmaSpecialNakshatras().star(SpecialNakshatra.DESHA);
        assertEquals(Nakshatra.PURVA_PHALGUNI, fromLagna);
        assertEquals(Graha.VENUS, fromLagna.lord());
        assertEquals(List.of(Graha.MARS, Graha.SATURN), c.occupants(fromLagna));
        assertEquals(Nakshatra.ASHWINI, fromMoon);
        assertEquals(Graha.KETU, fromMoon.lord());
        assertEquals(List.of(), c.occupants(fromMoon));
    }

    /** A Moon in Abhijit's arc is an occupant of Abhijit, but the count still starts from Uttara Ashadha. */
    @Test
    void abhijitIsNeverTheStart() {
        Chart c = Charts.lagna(Rashi.PISCES, 20).put(Graha.MOON, Rashi.CAPRICORN, 8).chart();
        assertEquals(Nakshatra.UTTARA_ASHADHA, c.janmaSpecialNakshatras().start());
        assertEquals(List.of(Graha.MOON), c.occupants(Abhijit.ABHIJIT));
        assertEquals(List.of(Graha.MOON), c.occupants(Nakshatra.UTTARA_ASHADHA));
    }

    /** Occupants; if there are none, the lord, and whoever is with it when it is a node. */
    @Test
    void significators() {
        Chart c = Charts.lagna(Rashi.PISCES, 20).put(Graha.MOON, Rashi.SCORPIO, 25).put(Graha.VENUS, Rashi.PISCES, 28)
                .put(Graha.KETU, Rashi.CAPRICORN, 22).put(Graha.SATURN, Rashi.CAPRICORN, 15).chart();
        assertPlace(SpecialReading.fromLagna(c), Nakshatra.PURVA_PHALGUNI, List.of(6), Basis.LORD, List.of(Graha.VENUS));
        assertPlace(SpecialReading.fromMoon(c), Nakshatra.ASHWINI, List.of(2), Basis.NODE_LORD, List.of(Graha.KETU, Graha.SATURN));

        c = Charts.lagna(Rashi.PISCES, 20).put(Graha.MOON, Rashi.SCORPIO, 25).put(Graha.KETU, Rashi.CAPRICORN, 22).chart();
        assertPlace(SpecialReading.fromMoon(c), Nakshatra.ASHWINI, List.of(2), Basis.LORD, List.of(Graha.KETU));

        c = Charts.lagna(Rashi.PISCES, 20).put(Graha.MOON, Rashi.SCORPIO, 25).put(Graha.MARS, Rashi.ARIES, 5).put(Graha.RAHU, Rashi.ARIES, 9).chart();
        assertPlace(SpecialReading.fromMoon(c), Nakshatra.ASHWINI, List.of(2), Basis.OCCUPANT, List.of(Graha.MARS, Graha.RAHU));
    }

    private static void assertPlace(SpecialReading r, Star star, List<Integer> houses, Basis basis, List<Graha> significators) {
        SpecialReading.Place p = r.places().stream().filter(x -> x.special() == SpecialNakshatra.DESHA).findFirst().orElseThrow();
        assertEquals(star, p.star());
        assertEquals(houses, p.houses());
        assertEquals(basis, p.basis());
        assertEquals(significators, p.significators());
    }
}
