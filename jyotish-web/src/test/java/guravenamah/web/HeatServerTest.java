package guravenamah.web;

import com.sun.net.httpserver.HttpServer;
import guravenamah.ephemeris.SwissEph;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/** The page and the four endpoints, on the BPHS Pindayu example chart (Santhanam vol 1). */
class HeatServerTest {
    static final String BIRTH = "date=1944-05-21&time=19:01:15&tz=Asia/Kolkata&lat=13.6667&lon=79.3333";
    static HttpServer server;
    static String base;
    static final HttpClient http = HttpClient.newBuilder().proxy(HttpClient.Builder.NO_PROXY).build();

    @BeforeAll
    static void start() throws Exception {
        SwissEph.init(Path.of(System.getProperty("swe.lib")), Path.of(System.getProperty("swe.ephe")));
        server = new HeatServer().start(0);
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

    @Test
    void natal() throws Exception {
        HttpResponse<String> r = get("/api/natal?" + BIRTH);
        assertEquals(200, r.statusCode(), r.body());
        assertTrue(r.body().contains("\"birthUtc\":\"1944-05-21T12:31:15Z\""), r.body());   // Asia/Kolkata was +06:30 in 1944
        assertTrue(r.body().contains("\"g\":\"SATURN\""));
        assertTrue(r.body().contains("\"sav\":["));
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

    @Test
    void missingParameter() throws Exception {
        HttpResponse<String> r = get("/api/natal?date=1944-05-21");
        assertEquals(400, r.statusCode());
        assertTrue(r.body().contains("missing parameter"));
    }
}
