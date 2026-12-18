package guravenamah.web;

import com.sun.net.httpserver.HttpServer;
import guravenamah.ephemeris.SwissEph;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/** Saved families: links between saved charts. The "family" is made of public book charts. */
class FamiliesTest {
    static final String PINDAYU = "date=1944-05-21&time=19:01:15&tz=Asia/Kolkata&lat=13.6667&lon=79.3333";
    static final String ADHANA = "date=1984-02-17&time=22:35&tz=Asia/Kolkata&lat=28.6139&lon=77.2090";
    static final HttpClient http = HttpClient.newBuilder().proxy(HttpClient.Builder.NO_PROXY).build();
    @TempDir
    static Path dir;
    static HttpServer server;

    @BeforeAll
    static void start() throws Exception {
        SwissEph.init(Path.of(System.getProperty("swe.lib")), Path.of(System.getProperty("swe.ephe")));
        server = new HeatServer(dir.resolve("people.tsv")).start(0);
    }

    @AfterAll
    static void stop() {
        server.stop(0);
    }

    static HttpResponse<String> send(String method, String path, String body, boolean header) throws Exception {
        HttpRequest.Builder b = HttpRequest.newBuilder(URI.create("http://localhost:" + server.getAddress().getPort() + path))
                .method(method, body == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(body));
        if (header) b.header("X-GuraveNamah", "1");
        return http.send(b.build(), HttpResponse.BodyHandlers.ofString());
    }

    static void refused(int status, String why, String body) throws Exception {
        HttpResponse<String> r = send("POST", "/api/families", body, true);
        assertEquals(status, r.statusCode(), r.body());
        assertTrue(r.body().contains(why), r.body());
    }

    @Test
    void familiesLinkSavedCharts() throws Exception {
        HttpResponse<String> empty = send("GET", "/api/families", null, false);
        assertEquals("{\"families\":[]}", empty.body());
        assertTrue(empty.headers().firstValue("Access-Control-Allow-Origin").isEmpty(), "other sites must not read the list");
        for (String p : new String[]{"First&" + PINDAYU, "Second&" + ADHANA, "Third&" + PINDAYU, "Fourth&" + ADHANA}) {
            assertEquals(200, send("POST", "/api/people", "name=" + p, true).statusCode());
        }
        String people = Files.readString(dir.resolve("people.tsv"));

        assertEquals(403, send("POST", "/api/families", "name=Book&husband=First", false).statusCode());
        // Names are matched ignoring case and kept as the charts spell them; children keep their order.
        HttpResponse<String> r = send("POST", "/api/families", "name=Book&husband=first&wife=SECOND&child.1=Third&child.2=Fourth", true);
        assertEquals("{\"name\":\"Book\",\"husband\":\"First\",\"wife\":\"Second\",\"children\":[\"Third\",\"Fourth\"]}", r.body());
        assertEquals("family\trole\tperson\nBook\thusband\tFirst\nBook\twife\tSecond\nBook\tchild\tThird\nBook\tchild\tFourth\n",
                Files.readString(dir.resolve("families.tsv")), "names only: birth details stay with the charts");
        // Saving the same name again replaces it, here without a husband
        send("POST", "/api/families", "name=book&wife=Second&child.1=Fourth", true);
        assertEquals("{\"families\":[{\"name\":\"book\",\"husband\":null,\"wife\":\"Second\",\"children\":[\"Fourth\"]}]}",
                send("GET", "/api/families", null, false).body());

        refused(400, "husband: no saved chart is called Nobody", "name=Bad&husband=Nobody");
        refused(400, "First is in the family twice", "name=Bad&husband=First&child.1=first");
        refused(400, "at least one member", "name=Bad");
        refused(400, "missing parameter: name", "husband=First");
        refused(400, "tabs and line breaks", "name=A%09b&husband=First");
        refused(400, "too long", "name=" + "x".repeat(40000));

        // A member's chart cannot be deleted from under the family
        HttpResponse<String> used = send("DELETE", "/api/people?name=second", null, true);
        assertEquals(409, used.statusCode(), used.body());
        assertTrue(used.body().contains("is in the family book"), used.body());
        assertEquals(people, Files.readString(dir.resolve("people.tsv")));

        assertEquals(404, send("DELETE", "/api/families?name=other", null, true).statusCode());
        assertEquals(200, send("DELETE", "/api/families?name=BOOK", null, true).statusCode());
        assertEquals("{\"families\":[]}", send("GET", "/api/families", null, false).body());
        assertEquals(people, Files.readString(dir.resolve("people.tsv")), "the members' charts stay");
        assertEquals(200, send("DELETE", "/api/people?name=Second", null, true).statusCode());
    }
}
