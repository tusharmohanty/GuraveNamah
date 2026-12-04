package guravenamah.ephemeris;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChartServerTest {
    private static HttpServer server;
    private static String base;
    private static final HttpClient HTTP = HttpClient.newBuilder().proxy(HttpClient.Builder.NO_PROXY).build();

    @BeforeAll
    static void start() throws Exception {
        Native.init();
        server = new ChartServer().start(0);
        base = "http://127.0.0.1:" + server.getAddress().getPort();
    }

    @AfterAll
    static void stop() {
        server.stop(0);
    }

    private static HttpResponse<String> get(String path) throws Exception {
        return HTTP.send(HttpRequest.newBuilder(URI.create(base + path)).build(), HttpResponse.BodyHandlers.ofString());
    }

    @Test
    void chartJson() throws Exception {
        HttpResponse<String> r = get("/chart?date=1944-05-21&time=19:01:15&tz=Asia/Kolkata&lat=13.6667&lon=79.3333");
        assertEquals(200, r.statusCode(), r.body());
        String b = r.body();
        assertTrue(b.contains("\"utcOffset\":\"+06:30:00\""), b);
        assertTrue(b.contains("\"name\":\"LAHIRI\""), b);
        assertTrue(b.contains("\"name\":\"Lagna\",\"longitude\":210."), b);
        assertTrue(b.contains("\"name\":\"Rahu\""), b);
        assertTrue(b.contains("\"name\":\"Ketu\""), b);
        assertTrue(b.contains("\"retrograde\":true"), b);
        assertTrue(b.contains("\"system\":\"W\""), b);
    }

    @Test
    void health() throws Exception {
        HttpResponse<String> r = get("/health");
        assertEquals(200, r.statusCode());
        assertTrue(r.body().contains("2.10.04"), r.body());
    }

    @Test
    void badInput() throws Exception {
        assertEquals(400, get("/chart?date=1944-05-21&time=19:01:15&lat=13&lon=79").statusCode());
        assertEquals(400, get("/chart?date=1944-05-21&time=19:01:15&tz=Mars/Base&lat=13&lon=79").statusCode());
        assertEquals(422, get("/chart?date=1700-01-01&time=12:00&tz=%2B05:30&lat=13&lon=79").statusCode());
    }
}
