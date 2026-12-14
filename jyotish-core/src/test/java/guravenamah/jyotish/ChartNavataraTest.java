package guravenamah.jyotish;

import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.Nakshatra;
import guravenamah.jyotish.model.Navatara;
import guravenamah.jyotish.model.Rashi;
import guravenamah.jyotish.model.Tara;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ChartNavataraTest {
    /** The lagna and the Moon each start their own count, so one planet can rule a different tara in each. */
    @Test
    void theMoonAndTheLagnaStartTheirOwnCount() {
        Chart c = Charts.lagna(Rashi.ARIES, 5).put(Graha.MOON, Rashi.TAURUS, 15).chart();
        assertEquals(new Navatara(Nakshatra.ROHINI), c.janmaNavatara());
        assertEquals(new Navatara(Nakshatra.ASHWINI), c.lagnaNavatara());
        assertEquals(Tara.SAMPAT, c.janmaNavatara().taraOf(Graha.MARS));
        assertEquals(Tara.PRATYARI, c.lagnaNavatara().taraOf(Graha.MARS));
    }
}
