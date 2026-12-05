package guravenamah.jyotish;

import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.Rashi;
import guravenamah.jyotish.model.Transit;
import guravenamah.jyotish.model.TransitEvent;
import guravenamah.jyotish.model.TransitEvent.Kind;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import static guravenamah.jyotish.model.Graha.*;
import static org.junit.jupiter.api.Assertions.*;

/** Transits for Feb-May 2024 against a synthetic natal chart. */
class TransitTest {
    static final Parashari P = Parashari.standard();

    @BeforeAll
    static void init() {
        Charts.loadNative();
    }

    static TransitEvent find(List<TransitEvent> ev, Graha g, Kind k) {
        return ev.stream().filter(e -> e.graha() == g && e.kind() == k).findFirst().orElseThrow();
    }

    @Test
    void stationsAndIngresses() {
        List<TransitEvent> ev = P.transits().events(Instant.parse("2024-02-01T00:00:00Z"), Instant.parse("2024-05-06T00:00:00Z"));
        // Mercury's 2024 stations (published tropical times 1 Apr 22:14 UTC and 25 Apr 12:54 UTC; sidereal is minutes off).
        TransitEvent r = find(ev, MERCURY, Kind.STATION_RETROGRADE);
        assertTrue(Duration.between(Instant.parse("2024-04-01T22:14:00Z"), r.when()).abs().toHours() < 2, r.toString());
        assertEquals(Rashi.ARIES, r.sign());
        TransitEvent d = find(ev, MERCURY, Kind.STATION_DIRECT);
        assertTrue(Duration.between(Instant.parse("2024-04-25T12:54:00Z"), d.when()).abs().toHours() < 2, d.toString());
        assertEquals(Rashi.PISCES, d.sign());
        // Jupiter leaves Aries for Taurus on 1 May 2024.
        TransitEvent j = ev.stream().filter(e -> e.graha() == JUPITER && e.kind() == Kind.INGRESS).findFirst().orElseThrow();
        assertEquals(Rashi.TAURUS, j.sign());
        assertEquals("2024-05-01", j.when().toString().substring(0, 10));
        // Events are in time order and none for the Moon.
        for (int i = 1; i < ev.size(); i++) assertFalse(ev.get(i).when().isBefore(ev.get(i - 1).when()));
        assertTrue(ev.stream().noneMatch(e -> e.graha() == MOON));
    }

    @Test
    void readAgainstNatal() {
        // Natal: Libra lagna and Moon; Mars at Libra 16°. On 15 Feb 2024 Jupiter is in Aries (7th) and Saturn in
        // Aquarius (5th); Ketu at Virgo ~24° is over a natal planet placed there.
        Chart natal = Charts.lagna(Rashi.LIBRA, 1).put(MOON, Rashi.LIBRA, 9).put(MARS, Rashi.LIBRA, 16)
                .put(SATURN, Rashi.VIRGO, 24).chart();
        List<Transit> t = P.transits().transits(natal, Instant.parse("2024-02-15T00:00:00Z"));
        Transit jup = t.stream().filter(x -> x.graha() == JUPITER).findFirst().orElseThrow();
        assertEquals(7, jup.houseFromLagna());
        assertEquals(7, jup.houseFromMoon());
        assertEquals(P.ashtakavarga().ashtakavarga(natal).bav(JUPITER, Rashi.ARIES), jup.bindus());
        Transit sat = t.stream().filter(x -> x.graha() == SATURN).findFirst().orElseThrow();
        assertEquals(5, sat.houseFromLagna());
        Transit ketu = t.stream().filter(x -> x.graha() == KETU).findFirst().orElseThrow();
        assertEquals(-1, ketu.bindus());
        assertTrue(ketu.overNatal().contains(SATURN), ketu.toString());
    }
}
