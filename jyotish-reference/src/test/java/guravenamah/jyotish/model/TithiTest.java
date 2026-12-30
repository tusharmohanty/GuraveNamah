package guravenamah.jyotish.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** The tithi is the Moon's distance ahead of the Sun, in steps of 12° (confirmed/tithi-pravesh.md). */
class TithiTest {
    private static Tithi at(double sun, double moon) {
        return Tithi.of(new Longitude(sun), new Longitude(moon));
    }

    @Test
    void twelveDegreesEach() {
        assertEquals(Tithi.SHUKLA_PRATIPADA, at(5, 5));
        assertEquals(Tithi.SHUKLA_DVITIYA, at(5, 17));
        assertEquals(Tithi.PURNIMA, at(5, 184.9));
        assertEquals(Tithi.KRISHNA_PRATIPADA, at(5, 185));
        assertEquals(Tithi.AMAVASYA, at(5, 4.9));
        assertEquals(Tithi.SHUKLA_TRITIYA, at(350, 15));   // across the start of the zodiac
    }

    @Test
    void namesAndNumbers() {
        assertEquals(30, Tithi.values().length);
        assertEquals("Krishna Tritiya", Tithi.KRISHNA_TRITIYA.displayName());
        assertEquals(18, Tithi.KRISHNA_TRITIYA.number());
    }
}
