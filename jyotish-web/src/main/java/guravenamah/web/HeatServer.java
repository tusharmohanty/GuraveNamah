package guravenamah.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import guravenamah.ephemeris.Json;
import guravenamah.ephemeris.SwissEph;
import guravenamah.ephemeris.SwissEphException;
import guravenamah.jyotish.Parashari;
import guravenamah.jyotish.activation.Activation;
import guravenamah.jyotish.activation.DashaTransitActivation;
import guravenamah.jyotish.activation.HouseHeat;
import guravenamah.jyotish.activation.Layer;
import guravenamah.jyotish.activation.LordRelation;
import guravenamah.jyotish.activation.NatalReading;
import guravenamah.jyotish.activation.Reason;
import guravenamah.jyotish.model.BirthData;
import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Dasa;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.GrahaPosition;
import guravenamah.jyotish.model.Lordship;
import guravenamah.jyotish.model.Rashi;
import guravenamah.jyotish.model.Transit;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;

/**
 * The dasha and transit heat viewer: the page at / and its REST endpoints.
 * <pre>
 * GET /api/natal?date=&amp;time=&amp;tz=&amp;lat=&amp;lon=
 * GET /api/dasha?...birth...[&amp;depth=2]          Vimshottari, depth 1..3
 * GET /api/activation?...birth...&amp;at=2009-06-15[T12:00:00Z]
 * GET /api/timeline?...birth...[&amp;months=1200]    one column per month from birth
 * GET /health
 * </pre>
 * Environment: PORT (8080), SWE_LIB, SWE_EPHE_PATH, as for the ephemeris service.
 */
public final class HeatServer {
    /** Dasha month for the slider and timeline: a Julian year / 12. */
    public static final Duration MONTH = Duration.ofSeconds((long) (365.25 * 86400 / 12));
    private static final int CACHE = 32;

    private final Parashari p = Parashari.standard();
    private final DashaTransitActivation activation = new DashaTransitActivation(p);
    private final Map<String, NatalReading> cache = new LinkedHashMap<>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, NatalReading> e) {
            return size() > CACHE;
        }
    };

    public static void main(String[] args) throws IOException {
        String lib = System.getenv("SWE_LIB");
        String ephe = System.getenv().getOrDefault("SWE_EPHE_PATH", "/opt/swisseph/ephe");
        SwissEph.init(lib == null ? null : Path.of(lib), Path.of(ephe));
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        new HeatServer().start(port);
        System.out.println("Heat viewer on http://localhost:" + port + "/");
    }

    public HttpServer start(int port) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/", this::page);
        server.createContext("/health", ex -> send(ex, 200, Map.of("status", "ok")));
        server.createContext("/api/natal", ex -> api(ex, q -> natal(read(q))));
        server.createContext("/api/dasha", ex -> api(ex, q -> dasha(read(q), Integer.parseInt(q.getOrDefault("depth", "2")))));
        server.createContext("/api/activation", ex -> api(ex, q -> activation(read(q), instant(required(q, "at")))));
        server.createContext("/api/timeline", ex -> api(ex, q -> timeline(read(q), Integer.parseInt(q.getOrDefault("months", "1200")))));
        server.setExecutor(Executors.newFixedThreadPool(4));
        server.start();
        return server;
    }

    // ---- Endpoints ----

    Map<String, Object> natal(NatalReading nr) {
        Chart c = nr.chart();
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("birthUtc", instantOf(c.julianDayUt()).toString());
        out.put("lagna", ordered("sign", c.lagnaRashi().number(), "deg", round(c.lagna().degreeInSign(), 2)));
        List<Object> planets = new ArrayList<>();
        for (Graha g : Graha.values()) {
            GrahaPosition pos = c.position(g);
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("g", g.name());
            m.put("lon", round(pos.longitude().degrees(), 3));
            m.put("sign", pos.rashi().number());
            m.put("house", c.houseOf(g));
            m.put("retro", pos.retrograde());
            m.put("nakshatra", pos.longitude().nakshatra().name());
            m.put("pada", pos.longitude().pada());
            m.put("natural", nr.natural().get(g) > 0 ? "BENEFIC" : "MALEFIC");
            m.put("functional", round(nr.functional().get(g), 3));
            m.put("yogakaraka", !g.isNode() && p.lordship().lordship(c, g).has(Lordship.Role.YOGAKARAKA));
            m.put("dignity", g.isNode() ? null : p.dignity().dignity(c, g).name());
            m.put("owns", c.housesOwnedBy(g));
            planets.add(m);
        }
        out.put("planets", planets);
        Map<String, Object> bav = new LinkedHashMap<>();
        for (Graha g : Graha.SEVEN) bav.put(g.name(), bySign(r -> nr.ashtakavarga().bav(g, r)));
        out.put("bav", bav);
        out.put("sav", bySign(r -> nr.ashtakavarga().sav(r)));
        return out;
    }

    Map<String, Object> dasha(NatalReading nr, int depth) {
        if (depth < 1 || depth > 3) throw new IllegalArgumentException("depth must be 1, 2 or 3");
        List<Object> periods = new ArrayList<>();
        for (Dasa d : nr.dasha().mahadashas()) periods.add(period(d, depth));
        return ordered("birthLord", nr.dasha().birthLord().name(), "periods", periods);
    }

    Map<String, Object> activation(NatalReading nr, Instant at) {
        Activation a = activation.at(nr, at, true);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("at", at.toString());
        List<Object> running = new ArrayList<>();
        for (Dasa d : a.running()) {
            running.add(ordered("level", d.level(), "lords", d.lords().stream().map(Enum::name).toList(),
                    "start", d.start().toString(), "end", d.end().toString()));
        }
        out.put("running", running);
        List<Object> rel = new ArrayList<>();
        for (LordRelation r : a.relations()) {
            rel.add(ordered("from", r.from().name(), "to", r.to().name(), "dist", r.distance(), "tone", r.tone().name(),
                    "bias", r.bias()));
        }
        out.put("relations", rel);
        List<Object> houses = new ArrayList<>();
        for (HouseHeat h : a.houses()) {
            houses.add(ordered("house", h.house(), "dasha", layer(h.dasha(), true), "transit", layer(h.transit(), true)));
        }
        out.put("houses", houses);
        List<Object> tr = new ArrayList<>();
        for (Transit t : a.transits()) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("g", t.graha().name());
            m.put("lon", round(t.longitude().degrees(), 3));
            m.put("sign", t.longitude().rashi().number());
            m.put("house", t.houseFromLagna());
            m.put("retro", t.retrograde());
            m.put("bav", t.bindus());
            m.put("sav", t.sav());
            tr.add(m);
        }
        out.put("transits", tr);
        return out;
    }

    /** Compact: houses[month] = 12 x [dasha activation, dasha heat, transit activation, transit heat]. */
    Map<String, Object> timeline(NatalReading nr, int months) {
        if (months < 1 || months > 1500) throw new IllegalArgumentException("months must be 1..1500");
        Instant birth = instantOf(nr.chart().julianDayUt());
        List<Object> rows = new ArrayList<>(months);
        for (int m = 0; m < months; m++) {
            Instant at = birth.plus(MONTH.multipliedBy(m)).plus(MONTH.dividedBy(2));
            Activation a = activation.at(nr, at, false);
            List<Object> row = new ArrayList<>(12);
            for (HouseHeat h : a.houses()) {
                row.add(List.of(round(h.dasha().activation(), 3), round(h.dasha().heat(), 3),
                        round(h.transit().activation(), 3), round(h.transit().heat(), 3)));
            }
            rows.add(row);
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("start", birth.toString());
        out.put("monthSeconds", MONTH.getSeconds());
        out.put("houses", rows);
        return out;
    }

    // ---- Helpers ----

    private static Map<String, Object> period(Dasa d, int depth) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("lords", d.lords().stream().map(Enum::name).toList());
        m.put("start", d.start().toString());
        m.put("end", d.end().toString());
        List<Object> sub = new ArrayList<>();
        if (d.level() < depth) for (Dasa s : d.sub()) sub.add(period(s, depth));
        m.put("sub", sub);
        return m;
    }

    private static Map<String, Object> layer(Layer l, boolean why) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("a", round(l.activation(), 3));
        m.put("heat", round(l.heat(), 3));
        m.put("raw", round(l.raw(), 3));
        if (why) {
            List<Object> w = new ArrayList<>();
            for (Reason r : l.why()) w.add(ordered("text", r.text(), "amt", round(r.amount(), 3), "heat", round(r.heat(), 3)));
            m.put("why", w);
        }
        return m;
    }

    /** Map that keeps the key order given, for readable JSON. */
    static Map<String, Object> ordered(Object... kv) {
        Map<String, Object> m = new LinkedHashMap<>();
        for (int i = 0; i < kv.length; i += 2) m.put((String) kv[i], kv[i + 1]);
        return m;
    }

    private static List<Integer> bySign(java.util.function.ToIntFunction<Rashi> f) {
        List<Integer> out = new ArrayList<>(12);
        for (Rashi r : Rashi.values()) out.add(f.applyAsInt(r));
        return out;
    }

    NatalReading read(Map<String, String> q) {
        BirthData b = new BirthData(null, LocalDate.parse(required(q, "date")), LocalTime.parse(required(q, "time")),
                required(q, "tz"), Double.parseDouble(required(q, "lat")), Double.parseDouble(required(q, "lon")), null);
        String key = b.date() + "|" + b.time() + "|" + b.timeZone() + "|" + b.latitude() + "|" + b.longitude();
        synchronized (cache) {
            NatalReading nr = cache.get(key);
            if (nr != null) return nr;
        }
        NatalReading nr = activation.read(p.charts().build(b));
        synchronized (cache) {
            cache.put(key, nr);
        }
        return nr;
    }

    static Instant instant(String s) {
        return s.length() == 10 ? Instant.parse(s + "T12:00:00Z") : Instant.parse(s);
    }

    static Instant instantOf(double jd) {
        return Instant.ofEpochMilli(Math.round((jd - 2440587.5) * 86400000.0));
    }

    static double round(double x, int places) {
        double f = Math.pow(10, places);
        return Math.round(x * f) / f;
    }

    private static String required(Map<String, String> q, String key) {
        String v = q.get(key);
        if (v == null || v.isBlank()) throw new IllegalArgumentException("missing parameter: " + key);
        return v;
    }

    private interface Handler {
        Map<String, Object> handle(Map<String, String> q);
    }

    private void api(HttpExchange ex, Handler h) throws IOException {
        if (!"GET".equals(ex.getRequestMethod())) {
            send(ex, 405, Map.of("error", "use GET"));
            return;
        }
        try {
            send(ex, 200, h.handle(query(ex.getRequestURI().getRawQuery())));
        } catch (SwissEphException e) {
            send(ex, 422, Map.of("error", e.getMessage()));
        } catch (RuntimeException e) {
            send(ex, 400, Map.of("error", String.valueOf(e.getMessage())));
        }
    }

    private void page(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath();
        if (!path.equals("/") && !path.equals("/index.html")) {
            send(ex, 404, Map.of("error", "not found"));
            return;
        }
        try (InputStream in = HeatServer.class.getResourceAsStream("/web/index.html")) {
            byte[] bytes = in.readAllBytes();
            ex.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
            ex.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = ex.getResponseBody()) {
                os.write(bytes);
            }
        }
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
        ex.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }
}
