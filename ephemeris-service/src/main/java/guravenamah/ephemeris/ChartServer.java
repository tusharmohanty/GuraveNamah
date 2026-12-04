package guravenamah.ephemeris;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.Executors;

/**
 * REST wrapper.
 * GET /chart?date=1944-05-21&time=19:01:15&tz=Asia/Kolkata&lat=13.6667&lon=79.3333[&ayanamsa=LAHIRI&node=mean&houses=W]
 * GET /health
 * Environment: PORT (8080), SWE_LIB (path to libswejni.so), SWE_EPHE_PATH (directory with .se1 files).
 */
public final class ChartServer {
    private final ChartCalculator calculator = new ChartCalculator();

    public static void main(String[] args) throws IOException {
        String lib = System.getenv("SWE_LIB");
        String ephe = System.getenv().getOrDefault("SWE_EPHE_PATH", "/opt/swisseph/ephe");
        SwissEph.init(lib == null ? null : Path.of(lib), Path.of(ephe));
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        new ChartServer().start(port);
        System.out.println("Chart service on port " + port + ", Swiss Ephemeris " + SwissEph.version());
    }

    public HttpServer start(int port) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/chart", this::chart);
        server.createContext("/health", ex -> send(ex, 200, Map.of("status", "ok", "swissEphemeris", SwissEph.version())));
        server.setExecutor(Executors.newFixedThreadPool(4));
        server.start();
        return server;
    }

    private void chart(HttpExchange ex) throws IOException {
        if (!"GET".equals(ex.getRequestMethod())) {
            send(ex, 405, Map.of("error", "use GET"));
            return;
        }
        try {
            Map<String, String> q = query(ex.getRequestURI().getRawQuery());
            ChartRequest req = new ChartRequest(
                    LocalDate.parse(required(q, "date")),
                    LocalTime.parse(required(q, "time")),
                    required(q, "tz"),
                    Double.parseDouble(required(q, "lat")),
                    Double.parseDouble(required(q, "lon")),
                    Ayanamsa.parse(q.get("ayanamsa")),
                    "true".equalsIgnoreCase(q.get("node")),
                    q.getOrDefault("houses", "W").charAt(0));
            send(ex, 200, calculator.compute(req).toMap());
        } catch (SwissEphException e) {
            send(ex, 422, Map.of("error", e.getMessage()));
        } catch (RuntimeException e) {
            send(ex, 400, Map.of("error", String.valueOf(e.getMessage())));
        }
    }

    private static String required(Map<String, String> q, String key) {
        String v = q.get(key);
        if (v == null || v.isBlank()) throw new IllegalArgumentException("missing parameter: " + key);
        return v;
    }

    private static Map<String, String> query(String raw) {
        Map<String, String> m = new HashMap<>();
        if (raw == null) return m;
        for (String part : raw.split("&")) {
            int i = part.indexOf('=');
            if (i <= 0) continue;
            m.put(URLDecoder.decode(part.substring(0, i), StandardCharsets.UTF_8),
                    URLDecoder.decode(part.substring(i + 1), StandardCharsets.UTF_8));
        }
        return m;
    }

    private static void send(HttpExchange ex, int status, Map<String, ?> body) throws IOException {
        byte[] bytes = Json.write(new LinkedHashMap<>(body)).getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }
}
