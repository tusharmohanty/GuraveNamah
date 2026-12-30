package guravenamah.jyotish.life;

import guravenamah.jyotish.Charts;
import guravenamah.jyotish.Parashari;
import guravenamah.jyotish.activation.ChartReader;
import guravenamah.jyotish.activation.NatalReading;
import guravenamah.jyotish.model.BirthData;
import guravenamah.jyotish.model.Dasa;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.Karana;
import guravenamah.jyotish.model.NityaYoga;
import guravenamah.jyotish.model.Rashi;
import guravenamah.jyotish.model.Tithi;
import guravenamah.jyotish.model.TransitEvent;
import guravenamah.jyotish.vara.Panchanga;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Sade Sati and the reading of a stretch of life, on the viewer's example birth (Moon in Capricorn). */
class LifeTest {
    static final ChartReader READER = new ChartReader();
    static NatalReading nr;
    static List<SadeSati> all;

    @BeforeAll
    static void init() {
        Charts.loadNative();
        nr = READER.read(new BirthData(null, LocalDate.of(1985, 7, 5), LocalTime.of(10, 30), "Asia/Kolkata", 28.61, 77.21, null));
        all = READER.sadeSati(nr);
    }

    @Test
    void theirOrderAndLength() {
        assertEquals(Rashi.CAPRICORN, nr.chart().position(Graha.MOON).rashi());
        assertTrue(all.size() == 3 || all.size() == 4, "in a hundred years: " + all.size());
        for (SadeSati s : all) {
            double years = Duration.between(s.start(), s.end()).toDays() / 365.25;
            assertTrue(years > 6.5 && years < 9, "years: " + years);
            assertEquals(s.start(), s.phases().get(0).start());
            assertEquals(12, s.phases().get(0).fromMoon());
            assertEquals(2, s.phases().get(s.phases().size() - 1).fromMoon());
            for (SadeSati.Phase p : s.phases()) {
                assertEquals(p.fromMoon() == 12 ? Rashi.SAGITTARIUS : p.fromMoon() == 1 ? Rashi.CAPRICORN : Rashi.AQUARIUS, p.sign());
                assertTrue(p.start().isBefore(p.end()));
            }
        }
    }

    /** The same border crossings as the transit calculator, which finds them another way. */
    @Test
    void theCrossingsAgreeWithTheTransits() {
        SadeSati s = all.stream().filter(x -> x.start().isAfter(Instant.parse("2015-01-01T00:00:00Z"))).findFirst().orElseThrow();
        List<TransitEvent> saturn = Parashari.standard().transits().events(s.start().minus(Duration.ofDays(5)), s.end().plus(Duration.ofDays(5))).stream()
                .filter(e -> e.graha() == Graha.SATURN && e.kind() == TransitEvent.Kind.INGRESS).toList();
        for (SadeSati.Phase p : s.phases()) {
            assertTrue(saturn.stream().anyMatch(e -> e.sign() == p.sign() && Duration.between(e.when(), p.start()).abs().toMinutes() <= 2), p.toString());
        }
        long inside = saturn.stream().filter(e -> List.of(Rashi.SAGITTARIUS, Rashi.CAPRICORN, Rashi.AQUARIUS).contains(e.sign())).count();
        assertEquals(inside, s.phases().size());
    }

    @Test
    void aStretchHasEveryPeriodThatRanInIt() {
        Instant from = Instant.parse("2020-01-01T00:00:00Z"), to = Instant.parse("2021-01-01T00:00:00Z");
        SpanReading year = READER.during(nr, all, from, to);
        assertTrue(year.pratyantardashas().isEmpty(), "too long for them");
        assertFalse(year.antardashas().get(0).start().isAfter(from));
        assertFalse(year.antardashas().get(year.antardashas().size() - 1).end().isBefore(to));
        for (int i = 1; i < year.antardashas().size(); i++) {
            assertEquals(year.antardashas().get(i - 1).end(), year.antardashas().get(i).start());
        }
        assertFalse(year.sadeSati().isEmpty(), "Saturn was in Sagittarius and Capricorn in 2020");
        assertEquals(List.of(Graha.JUPITER, Graha.SATURN, Graha.RAHU, Graha.KETU).size(), year.slow().size());

        SpanReading day = READER.during(nr, all, from, from.plus(Duration.ofDays(1)));
        List<Dasa> running = nr.dasha().runningAt(2458849.5 + 0.5);   // noon of 1 January 2020
        assertTrue(day.pratyantardashas().contains(running.get(2)));
        assertThrows(IllegalArgumentException.class, () -> READER.during(nr, all, Instant.parse("1980-01-01T00:00:00Z"), Instant.parse("1980-02-01T00:00:00Z")));
    }

    @Test
    void theFiveLimbs() {
        Panchanga p = READER.panchanga(nr);
        double sun = nr.chart().position(Graha.SUN).longitude().degrees(), moon = nr.chart().position(Graha.MOON).longitude().degrees();
        assertEquals(Tithi.KRISHNA_TRITIYA, p.tithi());
        assertEquals("Friday", p.day().vara().displayName());
        assertEquals(nr.chart().janmaNakshatra(), p.nakshatra());
        assertEquals((int) ((sun + moon) % 360 / NityaYoga.SPAN), p.yoga().ordinal());
        // The third waning tithi is the 18th: its halves are the 35th and 36th karanas, Vanija and Vishti.
        assertTrue(p.karana() == Karana.VANIJA || p.karana() == Karana.VISHTI, p.karana().toString());
    }
}
