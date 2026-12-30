package guravenamah.web;

import com.sun.net.httpserver.HttpServer;
import guravenamah.ephemeris.SwissEph;
import guravenamah.jyotish.model.SpecialNakshatra;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/** The page, the four endpoints and the saved charts, on the BPHS Pindayu example chart (Santhanam vol 1). */
class HeatServerTest {
    static final String BIRTH = "date=1944-05-21&time=19:01:15&tz=Asia/Kolkata&lat=13.6667&lon=79.3333";
    static HttpServer server;
    static String base;
    static final HttpClient http = HttpClient.newBuilder().proxy(HttpClient.Builder.NO_PROXY).build();
    @TempDir
    static Path dir;

    @BeforeAll
    static void start() throws Exception {
        SwissEph.init(Path.of(System.getProperty("swe.lib")), Path.of(System.getProperty("swe.ephe")));
        server = new HeatServer(dir.resolve("saved/people.tsv")).start(0);
        base = "http://localhost:" + server.getAddress().getPort();
    }

    @AfterAll
    static void stop() {
        server.stop(0);
    }

    static HttpResponse<String> get(String path) throws Exception {
        return http.send(HttpRequest.newBuilder(URI.create(base + path)).build(), HttpResponse.BodyHandlers.ofString());
    }

    @Test
    void page() throws Exception {
        HttpResponse<String> r = get("/");
        assertEquals(200, r.statusCode());
        assertTrue(r.body().contains("<title>Dasha and Transit Heat</title>"));
    }

    /** The display names come from the Java reference as the page is served. */
    @Test
    void pageGetsItsNamesFromTheReference() throws Exception {
        String served = get("/").body();
        assertFalse(served.contains(PageReference.PLACEHOLDER));
        assertTrue(served.contains("\"VENUS\":\"Venus\""), "planets");
        assertTrue(served.contains("\"signs\":[\"Aries\",\"Taurus\""), "signs");
        assertTrue(served.contains("\"PURVA_PHALGUNI\":\"Purva Phalguni\""), "nakshatras");
        assertTrue(served.contains("\"WASTE\":\"heavy waste\""), "effects");
        assertTrue(served.contains("\"houses\":[[],[\"money\",\"food\",\"speech\",\"family\"],[],"), "what the houses signify");
        assertTrue(served.contains("\"MONDAY\":\"beautiful, a white light\""), "what the weekday says of the year");
        assertTrue(served.contains("\"MILK\":\"better health\""), "the remedy's offerings");
        assertTrue(served.contains("\"KSHEMA\":\"Kshema\""), "taras");
        assertTrue(served.contains("\"EXPLOITING\":\"exploiting\""), "manners");
        assertTrue(served.contains("\"JYESHTHA_MULA\":\"Jyeshtha–Mula\""), "gandantas");
    }

    @Test
    void natal() throws Exception {
        HttpResponse<String> r = get("/api/natal?" + BIRTH);
        assertEquals(200, r.statusCode(), r.body());
        assertTrue(r.body().contains("\"birthUtc\":\"1944-05-21T12:31:15Z\""), r.body());   // Asia/Kolkata was +06:30 in 1944
        assertTrue(r.body().contains("\"g\":\"SATURN\""));
        assertTrue(r.body().contains("\"janma\":{\"nakshatra\":\"KRITTIKA\",\"nadi\":\"ANTYA\"}"), r.body());
        assertTrue(r.body().contains("\"sav\":["));
        // The page shows each house's sign and lords from here: Scorpio rises, Taurus is the 7th with its co-lord.
        assertTrue(r.body().contains("{\"house\":1,\"sign\":8,\"lords\":[\"MARS\",\"KETU\"]}"), r.body());
        assertTrue(r.body().contains("{\"house\":7,\"sign\":2,\"lords\":[\"VENUS\",\"MOON\"]}"), r.body());
        // Every planet carries the Planet Strength Model's E and R, as the scorer gives them.
        assertEquals(9, r.body().split("\"e\":", -1).length - 1, r.body());
        assertEquals(9, r.body().split("\"r\":", -1).length - 1, r.body());
        var p = guravenamah.jyotish.Parashari.standard();
        var chart = p.charts().build(new guravenamah.jyotish.model.BirthData(null, java.time.LocalDate.of(1944, 5, 21),
                java.time.LocalTime.of(19, 1, 15), "Asia/Kolkata", 13.6667, 79.3333, null));
        var saturn = new guravenamah.jyotish.scoring.FiveLayerScorer(p).score(chart).planets()
                .get(guravenamah.jyotish.model.Graha.SATURN);
        var m = java.util.regex.Pattern.compile("\"g\":\"SATURN\"[^}]*\"e\":(-?[0-9.]+),\"r\":(-?[0-9.]+)")
                .matcher(r.body());
        assertTrue(m.find(), r.body());
        assertEquals(saturn.e(), Double.parseDouble(m.group(1)), 1e-3);
        assertEquals(saturn.r(), Double.parseDouble(m.group(2)), 1e-3);
        // The lagna and every planet say whether their pada is vargottama or Pushkara and which gandanta they are in, as the
        // core finds.
        var padas = guravenamah.jyotish.pada.PadaReading.of(chart);
        var l = padas.lagna();
        assertTrue(r.body().contains("\"lagna\":{\"sign\":8,\"deg\":" ), r.body());
        assertTrue(r.body().contains("\"nakshatra\":\"" + l.pada().nakshatra().name() + "\",\"pada\":" + l.pada().number()
                + ",\"vargottama\":" + l.vargottama() + ",\"pushkara\":" + l.pushkara() + ",\"gandanta\":" + gandanta(l.gandanta())
                + "}"), r.body());
        padas.grahas().forEach((g, pt) -> {
            var pm = java.util.regex.Pattern.compile("\"g\":\"" + g.name()
                            + "\"[^}]*\"vargottama\":(true|false),\"pushkara\":(true|false),\"gandanta\":(null|\"[A-Z_]+\")")
                    .matcher(r.body());
            assertTrue(pm.find(), g + " " + r.body());
            assertEquals(String.valueOf(pt.vargottama()), pm.group(1), g + " vargottama");
            assertEquals(String.valueOf(pt.pushkara()), pm.group(2), g + " pushkara");
            assertEquals(gandanta(pt.gandanta()), pm.group(3), g + " gandanta");
        });
        assertTrue(r.body().contains("\"sources\":{\"vargottama\":{\"author\":\"C.S. Patel\""), r.body());
        assertTrue(r.body().contains("\"pushkara\":{\"author\":\"C.S. Patel\",\"title\":\"Navamsa in Astrology\""), r.body());
        assertTrue(r.body().contains("\"rule\":\"confirmed/gandanta.md\""), r.body());
    }

    private static String gandanta(guravenamah.jyotish.model.Gandanta g) {
        return g == null ? "null" : "\"" + g.name() + "\"";
    }

    @Test
    void dasha() throws Exception {
        HttpResponse<String> r = get("/api/dasha?" + BIRTH + "&depth=2");
        assertEquals(200, r.statusCode(), r.body());
        assertTrue(r.body().startsWith("{\"birthLord\":"));
        assertEquals(400, get("/api/dasha?" + BIRTH + "&depth=4").statusCode());
    }

    @Test
    void activation() throws Exception {
        HttpResponse<String> r = get("/api/activation?" + BIRTH + "&at=1980-06-01");
        assertEquals(200, r.statusCode(), r.body());
        assertTrue(r.body().contains("\"relations\":["));
        assertTrue(r.body().contains("\"why\":[{\"text\":"));
        assertTrue(r.body().contains("\"transits\":[{\"g\":\"SUN\""));
    }

    @Test
    void timeline() throws Exception {
        HttpResponse<String> r = get("/api/timeline?" + BIRTH + "&months=24");
        assertEquals(200, r.statusCode(), r.body());
        assertTrue(r.body().contains("\"houses\":[[["));
    }

    private static final String NADI_SOURCE = "{\"author\":\"Sanjay Rath\",\"title\":\"Brihat Nakshatra\",\"edition\":\"ed. Chistabo, 2014\","
            + "\"section\":\"Naga Nadi\",\"pages\":\"15\",\"after\":null,\"text\":\"Sanjay Rath, Brihat Nakshatra (ed. Chistabo, 2014), "
            + "\\\"Naga Nadi\\\", p. 15\",\"rule\":\"confirmed/nadi-dosha.md\",\"note\":null}";

    /** Two unrelated public book charts (Santhanam's Pindayu and Adhana examples) stand in for a couple. */
    @Test
    void specialNakshatras() throws Exception {
        HttpResponse<String> r = get("/api/special-nakshatras?" + BIRTH);
        assertEquals(200, r.statusCode(), r.body());
        String b = r.body();
        assertTrue(b.startsWith("{\"lagna\":{\"start\":\""), b);
        for (SpecialNakshatra s : SpecialNakshatra.values()) {
            assertEquals(3, b.split("\"special\":\"" + s.name() + "\"", -1).length, s + " from the lagna and from the Moon");
        }
        assertTrue(b.contains("\"source\":{\"author\":\"Sanjay Rath\""), b);
        assertTrue(b.contains("\"rule\":\"confirmed/special-nakshatras.md\""), b);
        assertEquals(400, get("/api/special-nakshatras?date=1944-05-21").statusCode());
        assertTrue(get("/").body().contains("\"ABHIJIT\":\"Abhijit\""), "the page can name the 28th star");
    }

    @Test
    void tithiPravesh() throws Exception {
        String birth = "/api/tithi-pravesh?date=1985-07-05&time=10:30&tz=Asia/Kolkata&lat=28.61&lon=77.21&at=";
        HttpResponse<String> r = get(birth + "2015-01-01");
        assertEquals(200, r.statusCode(), r.body());
        // 2014 has two returns with the Sun in Gemini: the later is taken and the earlier is shown.
        assertTrue(r.body().startsWith("{\"year\":29,\"start\":{\"utc\":\"2014-07-14T21:"), r.body());
        assertTrue(r.body().contains("\"local\":\"2014-07-15T03:"), r.body());
        assertTrue(r.body().contains("\"choice\":\"CLOSER\",\"others\":[{\"utc\":\"2014-06-15T15:"), r.body());
        assertTrue(r.body().contains("\"tithi\":\"KRISHNA_TRITIYA\""), r.body());
        assertTrue(r.body().contains("\"day\":{\"vara\":\"MONDAY\",\"lord\":\"MOON\",\"hora\":22,\"horaLord\":\"MOON\"}"), r.body());
        String planets = r.body().substring(r.body().indexOf("\"planets\":["), r.body().indexOf("\"drishti\":["));
        assertEquals(9, planets.split("\"g\":", -1).length - 1, planets);
        assertTrue(r.body().contains("\"rule\":\"confirmed/tithi-pravesh.md\""), r.body());
        assertTrue(r.body().contains("\"ruler\":{\"g\":\"MOON\",\"owns\":[1,3],\"house\":10,\"sign\":11,"), r.body());
        assertTrue(r.body().contains("\"dayLord\":{\"g\":\"MOON\",\"house\":10,\"sign\":11,\"source\":"), r.body());
        assertTrue(r.body().contains("{\"house\":10,\"sign\":11,\"lords\":[{\"g\":\"SATURN\",\"house\":6,\"sign\":7,\"dignity\":\"EXALTED\",\"retro\":true},"
                + "{\"g\":\"RAHU\",\"house\":5,\"sign\":6,\"dignity\":"), r.body());
        assertEquals(9, r.body().split("\"rashi\":\\[", -1).length - 1, r.body());
        assertEquals(9, get("/api/natal?" + BIRTH).body().split("\"rashi\":\\[", -1).length - 1);
        assertTrue(r.body().contains("\"previous\":{\"utc\":\"2013-"), r.body());
        assertTrue(get(birth + "1985-08-01").body().contains("\"previous\":null"));
        assertEquals(400, get(birth + "1980-01-01").statusCode());
    }

    @Test
    void strengthVargasAndPanchanga() throws Exception {
        String r = get("/api/strength?" + BIRTH).body();
        assertEquals(7, r.split("\"ratio\":", -1).length - 1, r);
        assertEquals(9, r.split("\"combust\":", -1).length - 1, r);
        assertEquals(1, r.split("\"ATMA\"", -1).length - 1, r);
        r = get("/api/vargas?" + BIRTH).body();
        assertEquals(16, r.split("\"varga\":", -1).length - 1, r);
        String natal = get("/api/natal?" + BIRTH).body();
        String d1 = r.substring(r.indexOf("\"houses\""), r.indexOf("\"varga\":\"D2\""));
        int sun = natal.indexOf("{\"g\":\"SUN\"");
        String sign = natal.substring(natal.indexOf("\"sign\":", sun), natal.indexOf(",\"retro\"", sun));
        assertTrue(sign.matches("\"sign\":\\d+,\"deg\":[\\d.]+,\"house\":\\d+"), sign);   // the birth chart also gives the degree, which a varga has none of
        sign = sign.replaceFirst("\"deg\":[\\d.]+,", "");
        assertTrue(d1.contains("{\"g\":\"SUN\"," + sign + "}"), sign + " in " + d1);
        r = get("/api/panchanga?" + BIRTH).body();
        assertTrue(r.contains("\"day\":{\"vara\":\"SUNDAY\"") && r.contains("\"karana\":\""), r);   // 21 May 1944
        r = get("/api/sade-sati?" + BIRTH).body();
        assertTrue(r.startsWith("{\"sadeSati\":[{\"start\":\"19") && r.contains("\"fromMoon\":12"), r);
    }

    /** The owner's file is read, never written, and other pages cannot read the answer. */
    @Test
    void events() throws Exception {
        assertEquals(404, get("/api/events?name=Nobody").statusCode());
        HttpRequest.Builder post = HttpRequest.newBuilder(URI.create(base + "/api/people")).header("X-GuraveNamah", "1")
                .POST(HttpRequest.BodyPublishers.ofString("name=Event+Test&" + BIRTH));
        assertEquals(200, http.send(post.build(), HttpResponse.BodyHandlers.ofString()).statusCode());
        assertEquals("{\"name\":\"Event Test\",\"events\":[]}", get("/api/events?name=Event+Test").body());
        Path file = dir.resolve("saved/events.tsv");
        String text = EventStore.HEADER + "\nEvent Test\t1970-06-15\tday\tA day\t8,6\t1\nEvent Test\t1980-07-01\tyear\tA year\t10\t\n"
                + "Event Test\t1990-01-01\tperiod\tA time\t\t\nEvent Test\tnatal\tnatal\tAlways\t12\t\nSomeone else\t1990-01-01\tday\tNot shown\t1\t\n";
        Files.writeString(file, text);
        try {
            HttpResponse<String> r = get("/api/events?name=event+test");
            assertEquals(200, r.statusCode(), r.body());
            assertTrue(r.headers().firstValue("Access-Control-Allow-Origin").isEmpty());
            assertTrue(r.body().contains("{\"date\":\"1970-06-15\",\"precision\":\"DAY\",\"text\":\"A day\",\"houses\":[8,6],\"also\":[1],\"from\":\"1970-06-14T18:30:00Z\""), r.body());
            assertTrue(r.body().contains("{\"date\":null,\"precision\":\"LIFELONG\",\"text\":\"Always\",\"houses\":[12],\"also\":[]}"), r.body());
            assertTrue(r.body().contains("\"precision\":\"ABOUT\""), r.body());
            assertFalse(r.body().contains("Not shown"), r.body());
            assertEquals(text, Files.readString(file));
            Files.writeString(file, text + "Event Test\tsoon\tday\tBad\t1\t\n");
            r = get("/api/events?name=Event+Test");
            assertEquals(500, r.statusCode());
            assertTrue(r.body().contains("line 7"), r.body());
        } finally {
            Files.delete(file);
            http.send(HttpRequest.newBuilder(URI.create(base + "/api/people?name=Event+Test")).header("X-GuraveNamah", "1").DELETE().build(),
                    HttpResponse.BodyHandlers.ofString());
        }
    }

    @Test
    void coupleByNadi() throws Exception {
        String other = "date=1984-02-17&time=22:35&tz=Asia/Kolkata&lat=28.6139&lon=77.2090";
        HttpResponse<String> r = get("/api/match/nadi?" + as("husband", BIRTH) + "&" + as("wife", other));
        assertEquals(200, r.statusCode(), r.body());
        assertEquals("{\"husband\":{\"nakshatra\":\"KRITTIKA\",\"nadi\":\"ANTYA\"},"
                + "\"wife\":{\"nakshatra\":\"PURVA_PHALGUNI\",\"nadi\":\"MADHYA\"},\"balanced\":true,"
                + "\"dominance\":null,\"effects\":[],\"source\":" + NADI_SOURCE + "}", r.body());
        r = get("/api/match/nadi?" + as("husband", BIRTH) + "&" + as("wife", BIRTH));
        assertEquals("{\"husband\":{\"nakshatra\":\"KRITTIKA\",\"nadi\":\"ANTYA\"},"
                + "\"wife\":{\"nakshatra\":\"KRITTIKA\",\"nadi\":\"ANTYA\"},\"balanced\":false,"
                + "\"dominance\":\"WIFE\",\"effects\":[\"WASTE\",\"WHIMSICAL_ATTITUDES\"],\"source\":" + NADI_SOURCE + "}", r.body());

        // An error says whose birth it is.
        r = get("/api/match/nadi?" + as("husband", BIRTH));
        assertEquals(400, r.statusCode());
        assertTrue(r.body().contains("wife: missing parameter: date"), r.body());
        r = get("/api/match/nadi?" + as("husband", BIRTH.replace("lat=13.6667", "lat=99")) + "&" + as("wife", other));
        assertEquals(400, r.statusCode());
        assertTrue(r.body().contains("husband: latitude must be within"), r.body());
        assertEquals(400, get("/api/match/nadi?" + BIRTH).statusCode());
    }

    /** Public book charts stand in for a family of four: twelve readings, and only the children's have a child's effect. */
    @Test
    void familyByTara() throws Exception {
        String other = "date=1984-02-17&time=22:35&tz=Asia/Kolkata&lat=28.6139&lon=77.2090";
        HttpResponse<String> r = get("/api/match/taras?" + as("husband", BIRTH) + "&" + as("wife", other) + "&"
                + as("child.1", BIRTH) + "&" + as("child.2", other));
        assertEquals(200, r.statusCode(), r.body());
        assertTrue(r.body().startsWith("{\"members\":[{\"role\":\"HUSBAND\",\"janma\":{\"nakshatra\":\"KRITTIKA\",\"nadi\":\"ANTYA\"}},"
                + "{\"role\":\"WIFE\","), r.body());
        assertEquals(12, r.body().split("\"from\":", -1).length - 1);
        // Purva Phalguni is the 9th from Krittika, and Krittika the 2nd from Purva Phalguni
        assertTrue(r.body().contains("{\"from\":0,\"to\":1,\"tara\":\"ATIMITRA\",\"manner\":\"BLESSING\",\"tone\":\"SUPPORTIVE\","
                + "\"childEffect\":null}"), r.body());
        assertTrue(r.body().contains("{\"from\":1,\"to\":2,\"tara\":\"SAMPAT\",\"manner\":\"BLESSING\",\"tone\":\"SUPPORTIVE\","
                + "\"childEffect\":\"AUSPICIOUS\"}"), r.body());
        assertTrue(r.body().endsWith("\"source\":{\"author\":\"Sanjay Rath\",\"title\":\"Brihat Nakshatra\",\"edition\":\"ed. Chistabo, 2014\","
                + "\"section\":\"Navatara relationships\",\"pages\":\"42–45\",\"after\":\"Garga\",\"text\":\"Sanjay Rath, Brihat Nakshatra "
                + "(ed. Chistabo, 2014), \\\"Navatara relationships\\\", pp. 42–45, after Garga\",\"rule\":\"confirmed/relatives-tara.md\","
                + "\"note\":\"The tone is our label for the manner, not the book's.\"}}"), r.body());

        r = get("/api/match/taras?" + as("wife", BIRTH));
        assertEquals(400, r.statusCode());
        assertTrue(r.body().contains("at least two members"), r.body());
        r = get("/api/match/taras?" + as("wife", BIRTH) + "&child.1.date=2001-01-01");
        assertEquals(400, r.statusCode());
        assertTrue(r.body().contains("child.1: missing parameter"), r.body());
    }

    /** The birth parameters with {@code who} and a dot in front of each. */
    private static String as(String who, String birth) {
        return who + "." + birth.replace("&", "&" + who + ".");
    }

    @Test
    void degreesAndMinutes() throws Exception {
        // 13°40'N 79°20'E is the same place as 13.6667 / 79.3333 to within 0.0001°
        String dm = "date=1944-05-21&time=19:01:15&tz=Asia/Kolkata&lat=13%C2%B040%E2%80%B2N&lon=79E20";
        HttpResponse<String> r = get("/api/natal?" + dm);
        assertEquals(200, r.statusCode(), r.body());
        assertTrue(r.body().endsWith(",\"place\":{\"lat\":13.666667,\"lon\":79.333333}}"), r.body());
        HttpResponse<String> bad = get("/api/natal?date=1944-05-21&time=19:01:15&tz=Asia/Kolkata&lat=79E20&lon=79E20");
        assertEquals(400, bad.statusCode());
        assertTrue(bad.body().contains("latitude takes N or S"), bad.body());
    }

    @Test
    void missingParameter() throws Exception {
        HttpResponse<String> r = get("/api/natal?date=1944-05-21");
        assertEquals(400, r.statusCode());
        assertTrue(r.body().contains("missing parameter"));
    }

    static HttpResponse<String> change(String method, String path, String body, boolean header) throws Exception {
        HttpRequest.Builder b = HttpRequest.newBuilder(URI.create(base + path))
                .method(method, body == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(body))
                .header("Content-Type", "application/x-www-form-urlencoded");
        if (header) b.header("X-GuraveNamah", "1");
        return http.send(b.build(), HttpResponse.BodyHandlers.ofString());
    }

    @Test
    void savedCharts() throws Exception {
        HttpResponse<String> empty = get("/api/people");
        assertEquals(200, empty.statusCode(), empty.body());
        assertEquals("{\"people\":[]}", empty.body());
        assertTrue(empty.headers().firstValue("Access-Control-Allow-Origin").isEmpty(), "other sites must not read the list");

        // Without the custom header (what a cross-site form would send) nothing changes
        assertEquals(403, change("POST", "/api/people", "name=Pindayu&" + BIRTH, false).statusCode());

        HttpResponse<String> saved = change("POST", "/api/people", "name=Pindayu+example&" + BIRTH, true);
        assertEquals(200, saved.statusCode(), saved.body());
        assertEquals(200, change("POST", "/api/people", "name=Another&date=1985-07-05&time=10:30&tz=%2B05:30&lat=28.61&lon=77.21", true).statusCode());
        // Degrees and minutes are kept as typed
        assertEquals(200, change("POST", "/api/people", "name=Minutes&date=1985-07-05&time=10:30&tz=%2B05:30&lat=28%C2%B037%E2%80%B2N&lon=77E13", true).statusCode());
        assertTrue(get("/api/people").body().contains("{\"name\":\"Minutes\",\"date\":\"1985-07-05\",\"time\":\"10:30\",\"tz\":\"+05:30\",\"lat\":\"28°37′N\",\"lon\":\"77E13\"}"));
        assertEquals(200, change("DELETE", "/api/people?name=Minutes", null, true).statusCode());
        // Same name in another case replaces the entry
        assertEquals(200, change("POST", "/api/people", "name=another&date=1985-07-06&time=10:30&tz=%2B05:30&lat=28.61&lon=77.21", true).statusCode());

        String list = get("/api/people").body();
        assertEquals("{\"people\":[{\"name\":\"another\",\"date\":\"1985-07-06\",\"time\":\"10:30\",\"tz\":\"+05:30\",\"lat\":\"28.61\",\"lon\":\"77.21\"},"
                + "{\"name\":\"Pindayu example\",\"date\":\"1944-05-21\",\"time\":\"19:01:15\",\"tz\":\"Asia/Kolkata\",\"lat\":\"13.6667\",\"lon\":\"79.3333\"}]}", list);
        assertTrue(Files.readString(dir.resolve("saved/people.tsv"), StandardCharsets.UTF_8).startsWith("name\tdate\ttime\ttz\tlat\tlon\n"));

        // Birth details that cannot make a chart are refused
        assertEquals(400, change("POST", "/api/people", "name=Bad&date=1985-07-05&time=10:30&tz=Asia/Kolkata&lat=95&lon=77.21", true).statusCode());
        assertEquals(400, change("POST", "/api/people", "name=Bad&date=1985-13-05&time=10:30&tz=Asia/Kolkata&lat=28&lon=77.21", true).statusCode());
        assertEquals(400, change("POST", "/api/people", "name=Tab%09name&" + BIRTH, true).statusCode());
        assertEquals(400, change("POST", "/api/people", BIRTH, true).statusCode());

        assertEquals(403, change("DELETE", "/api/people?name=another", null, false).statusCode());
        assertEquals(200, change("DELETE", "/api/people?name=ANOTHER", null, true).statusCode());
        assertEquals(404, change("DELETE", "/api/people?name=another", null, true).statusCode());
        assertTrue(get("/api/people").body().startsWith("{\"people\":[{\"name\":\"Pindayu example\""));
    }
}
