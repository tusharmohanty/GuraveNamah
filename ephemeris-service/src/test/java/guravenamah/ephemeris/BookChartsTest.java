package guravenamah.ephemeris;

import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.Longitude;
import guravenamah.jyotish.model.Nakshatra;
import guravenamah.jyotish.model.Pada;
import guravenamah.jyotish.model.Rashi;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Worked example charts from Santhanam's BPHS translation (Vol 1 and 2, Ranjan Publications).
 * Every sign printed in the book's chart must match. Where the book prints degrees, the difference is
 * checked against a tolerance and written to target/verification/book-charts.md.
 * Book values are what the author printed (mostly from older Indian ephemerides), so small arc-minute
 * differences are expected; see docs/verification.md.
 */
class BookChartsTest {
    private static final ChartCalculator CALC = new ChartCalculator();
    private static final List<String> REPORT = new ArrayList<>();

    /** Planet tolerance (arc-minutes) when the book prints degrees; lagna gets more, it moves 1° in ~4 minutes. */
    private static final double PLANET_TOL_MIN = 8.0;
    private static final double MOON_TOL_MIN = 10.0;
    private static final double LAGNA_TOL_MIN = 45.0;

    @BeforeAll
    static void init() {
        Native.init();
    }

    @org.junit.jupiter.api.AfterAll
    static void writeReport() throws IOException {
        Path out = Path.of("target/verification/book-charts.md");
        Files.createDirectories(out.getParent());
        Files.writeString(out, String.join("\n", REPORT) + "\n");
    }

    // ---- charts ------------------------------------------------------------------------------------

    @Test
    void pindayuExample1944() {
        // Vol 1 ch. 43 notes, pp. 419-420: born 21.5.1944 19h 01m 15s (War Time) at 13N40 79E20.
        // Book: Lahiri ayanamsa 23-4-12. Asia/Kolkata in tzdb applies +6:30 war time for this date.
        Chart c = chart("1944-05-21", "19:01:15", "Asia/Kolkata", 13, 40, 79, 20);
        Map<String, String> e = new LinkedHashMap<>();
        e.put("Lagna", "Scorpio 0-48-34");
        e.put("Sun", "Taurus 7-12-18");
        e.put("Moon", "Aries 27-35-46");
        e.put("Mars", "Cancer 6-18-46");
        e.put("Mercury", "Aries 14-54-13");
        e.put("Jupiter", "Cancer 26-7-13");
        e.put("Venus", "Aries 27-17-50");
        e.put("Saturn", "Gemini 3-9-41");
        e.put("Rahu", "Cancer");
        e.put("Ketu", "Capricorn");
        check("Vol 1 p. 419-420, Pindayu example, 21 May 1944 19:01:15 war time, 13N40 79E20", c, e);
        reportAyanamsa(c, 23, 4, 12);
    }

    @Test
    void nishekaExample1984() {
        // Vol 1 ch. 4 notes, pp. 54-55: male born 17 Feb 1984 22h 35m IST, New Delhi. Ayanamsa 23-37-51.
        Chart c = chart("1984-02-17", "22:35:00", "Asia/Kolkata", 28, 39, 77, 13);
        Map<String, String> e = new LinkedHashMap<>();
        e.put("Lagna", "Libra 2-23-6");      // printed as 182°23'06"
        e.put("Moon", "Leo 14-17-0");        // 134°17'00"
        e.put("Saturn", "Libra 22-45-38");   // 202°45'38"
        e.put("Mars", "Libra");
        e.put("Sun", "Aquarius");
        e.put("Venus", "Capricorn");
        e.put("Mercury", "Capricorn");
        e.put("Jupiter", "Sagittarius");
        e.put("Rahu", "Taurus");
        e.put("Ketu", "Scorpio");
        check("Vol 1 p. 54-55, Nisheka example, 17 Feb 1984 22:35 IST, New Delhi", c, e);
        reportAyanamsa(c, 23, 37, 51);
        double mcBook = 94 + 36 / 60.0 + 6 / 3600.0;
        double diff = arcmin(c.mc(), mcBook);
        REPORT.add(String.format("| | MC (10th cusp) | 94°36'06\" | %s | %+.1f' |", Zodiac.dms(c.mc()), diff));
        assertTrue(Math.abs(diff) < 2, "MC");
    }

    @Test
    void adhanaChart1983() {
        // Vol 1 ch. 4 notes, p. 58: Adhana (conception) chart 4 June 1983 22:40 IST, New Delhi.
        Chart c = chart("1983-06-04", "22:40:00", "Asia/Kolkata", 28, 39, 77, 13);
        Map<String, String> e = new LinkedHashMap<>();
        e.put("Lagna", "Capricorn 10-20-37");
        e.put("Moon", "Aquarius 29-15-36");
        e.put("Mercury", "Aries");
        e.put("Sun", "Taurus");
        e.put("Mars", "Taurus");
        e.put("Rahu", "Gemini");
        e.put("Venus", "Cancer");
        e.put("Jupiter", "Scorpio R");
        e.put("Saturn", "Libra R");
        e.put("Ketu", "Sagittarius");
        check("Vol 1 p. 58, Adhana chart, 4 Jun 1983 22:40 IST, New Delhi", c, e);
    }

    @Test
    void indiraGandhi1917() {
        // Vol 1 ch. 24 notes, p. 202: 19 Nov 1917 23:17 IST, Allahabad 81E54 25N28.
        Chart c = chart("1917-11-19", "23:17:00", "+05:30", 25, 28, 81, 54);
        Map<String, String> e = new LinkedHashMap<>();
        e.put("Lagna", "Cancer 28-5");
        e.put("Saturn", "Cancer 21-48");
        e.put("Jupiter", "Taurus 15-0 R");
        e.put("Ketu", "Gemini 10-34");
        e.put("Mars", "Leo 16-23");
        e.put("Mercury", "Scorpio 13-11");
        e.put("Sun", "Scorpio 4-4");
        e.put("Venus", "Sagittarius 20-57");
        e.put("Rahu", "Sagittarius 10-34");
        e.put("Moon", "Capricorn 5-35");
        check("Vol 1 p. 202, Indira Gandhi, 19 Nov 1917 23:17 IST, Allahabad 25N28 81E54", c, e);
    }

    @Test
    void morarjiDesai1896() {
        // Vol 1 ch. 24 notes, p. 225: 29.2.1896 12:58 LMT, Bulsar. Coordinates not printed;
        // Valsad 20N36 72E56 used.
        Chart c = chart("1896-02-29", "12:58:00", "LMT", 20, 36, 72, 56);
        Map<String, String> e = new LinkedHashMap<>();
        e.put("Lagna", "Gemini");
        e.put("Jupiter", "Cancer");
        e.put("Moon", "Leo");
        e.put("Ketu", "Leo");
        e.put("Saturn", "Libra");
        e.put("Mars", "Capricorn");
        e.put("Mercury", "Capricorn");
        e.put("Venus", "Capricorn");
        e.put("Sun", "Aquarius");
        e.put("Rahu", "Aquarius");
        check("Vol 1 p. 225, Morarji Desai, 29 Feb 1896 12:58 LMT, Bulsar (20N36 72E56 assumed)", c, e);
    }

    @Test
    void tagore1861() {
        // Vol 1 ch. 24 notes, pp. 226-227: May 7, 1861 3.15 AM "IST" at 22N35 88E30.
        // IST did not exist in 1861; both +05:30 and local mean time give the printed signs.
        for (String tz : new String[]{"+05:30", "LMT"}) {
            Chart c = chart("1861-05-07", "03:15:00", tz, 22, 35, 88, 30);
            Map<String, String> e = new LinkedHashMap<>();
            e.put("Lagna", "Pisces");
            e.put("Moon", "Pisces");
            e.put("Sun", "Aries");
            e.put("Mercury", "Aries");
            e.put("Venus", "Aries");
            e.put("Mars", "Gemini");
            e.put("Ketu", "Gemini");
            e.put("Jupiter", "Cancer");
            e.put("Saturn", "Leo");
            e.put("Rahu", "Sagittarius");
            check("Vol 1 p. 227, Rabindranath Tagore, 7 May 1861 03:15 (" + tz + "), 22N35 88E30", c, e);
        }
    }

    @Test
    void amalaYoga1959() {
        // Vol 1 ch. 36 notes, p. 371: 16 May 1959 at 11 ghatis 29 vighatis after sunrise, 26N29 80E21.
        double lat = 26 + 29 / 60.0, lon = 80 + 21 / 60.0;
        LocalDateTime sunrise = CALC.sunrise(LocalDate.of(1959, 5, 16), "Asia/Kolkata", lat, lon, false);
        LocalDateTime birth = sunrise.plusSeconds((11 * 60 + 29) * 24L);   // 1 ghati = 24 min, 1 vighati = 24 s
        Chart c = CALC.compute(ChartRequest.of(birth.toLocalDate(), birth.toLocalTime(), "Asia/Kolkata", lat, lon));
        Map<String, String> e = new LinkedHashMap<>();
        e.put("Lagna", "Cancer 6-9");
        e.put("Ketu", "Pisces 17-36");
        e.put("Mercury", "Aries 12-18");
        e.put("Sun", "Taurus 1-17");
        e.put("Mars", "Gemini 27-17");
        e.put("Venus", "Gemini 12-57");
        e.put("Moon", "Leo 5-29");
        e.put("Rahu", "Virgo 17-36");
        e.put("Jupiter", "Scorpio 4-10");
        e.put("Saturn", "Sagittarius 13-6");
        check("Vol 1 p. 371, Amala yoga, 16 May 1959 11gh 29vi after sunrise (" + sunrise.toLocalTime().withNano(0)
                + " IST, upper limb) = " + birth.toLocalTime().withNano(0) + " IST, 26N29 80E21", c, e);
    }

    @Test
    void tilak1856() {
        // Vol 1 ch. 36 notes, pp. 378-379: July 23, 1856 at 0612 hrs at 18N32 73E57; time taken as LMT.
        Chart c = chart("1856-07-23", "06:12:00", "LMT", 18, 32, 73, 57);
        Map<String, String> e = new LinkedHashMap<>();
        e.put("Lagna", "Cancer");
        e.put("Sun", "Cancer");
        e.put("Venus", "Cancer");
        e.put("Mercury", "Gemini");
        e.put("Saturn", "Gemini");
        e.put("Mars", "Libra");
        e.put("Ketu", "Virgo");
        e.put("Jupiter", "Pisces");
        e.put("Moon", "Pisces");
        e.put("Rahu", "Pisces");
        check("Vol 1 p. 379, Bal Gangadhar Tilak, 23 Jul 1856 06:12 LMT, 18N32 73E57", c, e);

        // Navamsa chart printed on the same page. The lagna's navamsa is a known mismatch (see report).
        Map<String, String> d9 = Map.of("Moon", "Sagittarius", "Jupiter", "Sagittarius", "Mars", "Scorpio",
                "Venus", "Virgo", "Sun", "Virgo", "Ketu", "Virgo", "Rahu", "Pisces", "Mercury", "Aries",
                "Saturn", "Aquarius");
        REPORT.add("| | **Navamsa** | | | |");
        d9.forEach((name, sign) -> {
            String got = planet(c, name).position().nakshatraPada().navamsa().western();
            REPORT.add("| | " + name + " D9 | " + sign + " | " + got + " | " + (got.equals(sign) ? "ok" : "MISMATCH") + " |");
            assertEquals(sign, got, name + " navamsa");
        });
        String lagnaD9 = c.lagna().position().nakshatraPada().navamsa().western();
        REPORT.add("| | Lagna D9 | Sagittarius | " + lagnaD9 + " (lagna " + Zodiac.dms(c.lagna().position().degreeInSign())
                + "; Sagittarius needs 16°40'+) | " + (lagnaD9.equals("Sagittarius") ? "ok" : "MISMATCH") + " |");
    }

    @Test
    void vimshottariExampleVol2() {
        // Vol 2 ch. 46 notes: born 23 Nov 1930 2:15 PM; Moon 8s 13°0' (Sagittarius 13°), Mula pada 4. Place not
        // given; New Delhi used (the Moon's geocentric longitude barely depends on place).
        Chart c = chart("1930-11-23", "14:15:00", "Asia/Kolkata", 28, 39, 77, 13);
        Map<String, String> e = new LinkedHashMap<>();
        e.put("Moon", "Sagittarius 13-0");
        check("Vol 2 ch. 46, Vimshottari example, 23 Nov 1930 14:15 IST", c, e);
        Pada moon = c.planet(Graha.MOON).position().nakshatraPada();
        assertEquals(new Pada(Nakshatra.MULA, 4), moon);
        REPORT.add("| | Moon nakshatra | Mula pada 4 | " + moon.nakshatra().displayName() + " pada " + moon.number() + " | ok |");
    }

    // ---- helpers -----------------------------------------------------------------------------------

    private static Chart chart(String date, String time, String tz, int latD, int latM, int lonD, int lonM) {
        return CALC.compute(ChartRequest.of(LocalDate.parse(date), LocalTime.parse(time), tz,
                latD + latM / 60.0, lonD + lonM / 60.0));
    }

    private static Chart.Body planet(Chart c, String name) {
        return c.planet(Graha.find(name).orElseThrow());
    }

    private static String nakshatraAndPada(Longitude at) {
        return at.nakshatra().displayName() + " " + at.pada();
    }

    /** Expected values look like "Aries 27-35-46", "Taurus 15-0 R" or just "Leo". */
    private static void check(String title, Chart c, Map<String, String> expected) {
        REPORT.add("");
        REPORT.add("### " + title);
        REPORT.add("");
        REPORT.add("Computed: UT " + c.utc() + " (offset " + c.utcOffset() + "), Lahiri ayanamsa " + Zodiac.dms(c.ayanamsa()));
        REPORT.add("");
        REPORT.add("| | Body | Book | Computed | Difference |");
        REPORT.add("|---|---|---|---|---|");
        List<String> failures = new ArrayList<>();
        for (Map.Entry<String, String> en : expected.entrySet()) {
            String name = en.getKey();
            String[] parts = en.getValue().split(" ");
            Chart.Body b = name.equals("Lagna") ? c.lagna() : planet(c, name);
            String sign = b.position().rashi().western();
            String computed = sign + " " + Zodiac.dms(b.position().degreeInSign()) + (b.retrograde() ? " R" : "")
                    + ", " + nakshatraAndPada(b.position());
            String diffText;
            if (!sign.equals(parts[0])) {
                failures.add(name + " sign " + sign + " != " + parts[0]);
                diffText = "SIGN MISMATCH";
            } else if (parts.length > 1 && parts[1].contains("-")) {
                String[] dms = parts[1].split("-");
                double deg = Integer.parseInt(dms[0]) + Integer.parseInt(dms[1]) / 60.0
                        + (dms.length > 2 ? Integer.parseInt(dms[2]) / 3600.0 : 0);
                double bookLon = Longitude.of(Rashi.valueOf(parts[0].toUpperCase()), deg).degrees();
                double d = arcmin(b.longitude(), bookLon);
                double tol = name.equals("Lagna") ? LAGNA_TOL_MIN : name.equals("Moon") ? MOON_TOL_MIN : PLANET_TOL_MIN;
                if (Math.abs(d) > tol) failures.add(name + String.format(" off by %.1f'", d));
                String bookNak = nakshatraAndPada(new Longitude(bookLon));
                String ourNak = nakshatraAndPada(b.position());
                diffText = String.format("%+.1f'", d) + (bookNak.equals(ourNak) ? "" : " (book's degree gives " + bookNak + ")");
            } else {
                diffText = "sign ok";
            }
            if (en.getValue().endsWith(" R") && !b.retrograde()) failures.add(name + " should be retrograde");
            REPORT.add("| | " + name + " | " + en.getValue() + " | " + computed + " | " + diffText + " |");
        }
        assertTrue(failures.isEmpty(), title + ": " + failures);
    }

    private static void reportAyanamsa(Chart c, int d, int m, int s) {
        double book = d + m / 60.0 + s / 3600.0;
        REPORT.add(String.format("| | Ayanamsa | %d-%d-%d | %s | %+.1f\" |", d, m, s, Zodiac.dms(c.ayanamsa()),
                (c.ayanamsa() - book) * 3600));
    }

    /** Signed difference a - b in arc-minutes, wrapped to -180..180 degrees. */
    static double arcmin(double a, double b) {
        double d = Zodiac.norm(a - b);
        if (d > 180) d -= 360;
        return d * 60;
    }
}
