package guravenamah.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import guravenamah.ephemeris.Json;
import guravenamah.ephemeris.SwissEph;
import guravenamah.ephemeris.SwissEphException;
import guravenamah.jyotish.activation.Activation;
import guravenamah.jyotish.activation.ChartReader;
import guravenamah.jyotish.activation.HouseHeat;
import guravenamah.jyotish.activation.Layer;
import guravenamah.jyotish.activation.LordRelation;
import guravenamah.jyotish.activation.NatalReading;
import guravenamah.jyotish.activation.PlanetReading;
import guravenamah.jyotish.activation.Reason;
import guravenamah.jyotish.activation.Timeline;
import guravenamah.jyotish.matching.FamilyTaras;
import guravenamah.jyotish.matching.FamilyTaras.Member;
import guravenamah.jyotish.matching.FamilyTaras.Role;
import guravenamah.jyotish.matching.NadiMatch;
import guravenamah.jyotish.matching.TaraRelation;
import guravenamah.jyotish.drishti.DrishtiReading;
import guravenamah.jyotish.house.HouseReading;
import guravenamah.jyotish.life.SadeSati;
import guravenamah.jyotish.life.SpanReading;
import guravenamah.jyotish.model.Afflictions;
import guravenamah.jyotish.model.Bhava;
import guravenamah.jyotish.model.BirthData;
import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Citation;
import guravenamah.jyotish.model.Dasa;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.GrahaPosition;
import guravenamah.jyotish.model.Nakshatra;
import guravenamah.jyotish.model.Rashi;
import guravenamah.jyotish.model.Shadbala;
import guravenamah.jyotish.model.Transit;
import guravenamah.jyotish.model.VargaChart;
import guravenamah.jyotish.pada.PadaReading;
import guravenamah.jyotish.pravesh.DayLord;
import guravenamah.jyotish.pravesh.Ruler;
import guravenamah.jyotish.pravesh.TithiPravesh;
import guravenamah.jyotish.pravesh.YearReading;
import guravenamah.jyotish.special.SpecialReading;
import guravenamah.jyotish.strength.StrengthReading;
import guravenamah.jyotish.vara.Panchanga;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;

/**
 * The dasha and transit heat viewer: the page at / and its REST endpoints. Presentation only: it reads requests, asks
 * {@link ChartReader} and writes the answers as JSON. Rules, weights and judgements belong in jyotish-core.
 * <pre>
 * GET /api/natal?date=&amp;time=&amp;tz=&amp;lat=&amp;lon=
 * GET /api/dasha?...birth...[&amp;depth=2]          Vimshottari, depth 1..3
 * GET /api/activation?...birth...&amp;at=2009-06-15[T12:00:00Z]
 * GET /api/timeline?...birth...[&amp;months=1200]    one column per month from birth
 * GET /api/special-nakshatras?...birth...          the special nakshatras, from the lagna's and from the Moon's
 * GET /api/tithi-pravesh?...birth...&amp;at=2026-12-28   the Tithi Pravesh year running then, and its chart
 * GET /api/panchanga?...birth...                   the five limbs of the birth
 * GET /api/strength?...birth...                    shadbala, states, Mahapurusha yogas, chara karakas
 * GET /api/vargas?...birth...                      the sixteen divisional charts
 * GET /api/sade-sati?...birth...                   every Sade Sati of a hundred years
 * GET /api/events?name=                            the owner's events of a saved chart, with what ran then
 * GET /api/match/nadi?husband.date=&amp;husband.time=&amp;...&amp;wife.date=&amp;...   a couple compared by nadi
 * GET /api/match/taras?husband.date=&amp;...&amp;wife.date=&amp;...&amp;child.1.date=&amp;...   a family, everyone to everyone
 * GET    /api/people                              saved charts, by name
 * POST   /api/people   (form body: name + birth)  save or replace one; needs header X-GuraveNamah: 1
 * DELETE /api/people?name=                         delete one; needs header X-GuraveNamah: 1
 * GET, POST, DELETE /api/families                 the same for families: a name, and the names of saved charts as
 *                                                 husband, wife, child.1, child.2, ...
 * GET /health
 * </pre>
 * lat and lon take decimal degrees or degrees and minutes as horoscopes write them (28°37'N, 28 37 N, 28N37): see
 * {@link Coordinates}. /api/natal echoes the place it used, in decimal degrees.
 * <p>
 * Environment: PORT (8080), SWE_LIB, SWE_EPHE_PATH, as for the ephemeris service, and PEOPLE_FILE for the saved
 * charts (default ~/.guravenamah/people.tsv).
 * <p>
 * The saved charts, families and events are real people's data. /api/people, /api/families and /api/events send no CORS header, so other
 * web pages open in the same browser cannot read the lists, and changes need the custom header, which a cross-site form
 * cannot send.
 * Anyone who can reach the port directly can still read it: keep the server on a trusted network.
 */
public final class HeatServer {
    private static final int CACHE = 32;

    private static final String CHANGE_HEADER = "X-GuraveNamah";
    private static final int MAX_NAME = 80, MAX_CHILDREN = 20, MAX_BODY = 32768;

    private final ChartReader reader = new ChartReader();
    private final Map<String, NatalReading> cache = new LinkedHashMap<>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, NatalReading> e) {
            return size() > CACHE;
        }
    };
    private final PeopleStore people;
    private final FamilyStore families;
    private final EventStore events;

    public HeatServer(Path peopleFile) {
        this.people = new PeopleStore(peopleFile);
        this.families = new FamilyStore(people.file().resolveSibling("families.tsv"));
        this.events = new EventStore(people.file().resolveSibling("events.tsv"));
    }

    public static void main(String[] args) throws IOException {
        String lib = System.getenv("SWE_LIB");
        String ephe = System.getenv().getOrDefault("SWE_EPHE_PATH", "/opt/swisseph/ephe");
        SwissEph.init(lib == null ? null : Path.of(lib), Path.of(ephe));
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        String file = System.getenv("PEOPLE_FILE");
        HeatServer server = new HeatServer(file != null && !file.isBlank() ? Path.of(file)
                : Path.of(System.getProperty("user.home"), ".guravenamah", "people.tsv"));
        server.start(port);
        System.out.println("Heat viewer on http://localhost:" + port + "/, saved charts in " + server.people.file());
    }

    public HttpServer start(int port) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/", this::page);
        server.createContext("/health", ex -> send(ex, 200, Map.of("status", "ok")));
        server.createContext("/api/natal", ex -> api(ex, q -> {
            Map<String, Object> out = natal(read(q));
            out.put("place", ordered("lat", round(Coordinates.latitude(required(q, "lat")), 6),
                    "lon", round(Coordinates.longitude(required(q, "lon")), 6)));
            return out;
        }));
        server.createContext("/api/dasha", ex -> api(ex, q -> dasha(read(q), Integer.parseInt(q.getOrDefault("depth", "2")))));
        server.createContext("/api/activation", ex -> api(ex, q -> activation(read(q), instant(required(q, "at")))));
        server.createContext("/api/timeline", ex -> api(ex, q -> timeline(read(q), Integer.parseInt(q.getOrDefault("months", "1200")))));
        server.createContext("/api/special-nakshatras", ex -> api(ex, q -> specialNakshatras(read(q).chart())));
        server.createContext("/api/tithi-pravesh", ex -> api(ex, q -> {
            YearReading y = reader.year(read(q), instant(required(q, "at")));
            Map<String, Object> out = tithiPravesh(y);
            out.put("drishti", drishti(y.chart()));
            return out;
        }));
        server.createContext("/api/panchanga", ex -> api(ex, q -> panchanga(reader.panchanga(read(q)))));
        server.createContext("/api/strength", ex -> api(ex, q -> strength(reader.strength(read(q)))));
        server.createContext("/api/vargas", ex -> api(ex, q -> vargas(reader.vargas(read(q)))));
        server.createContext("/api/sade-sati", ex -> api(ex, q -> sadeSati(reader.sadeSati(read(q)))));
        server.createContext("/api/events", this::events);
        server.createContext("/api/match/nadi", ex -> api(ex, q -> nadi(reader.nadiMatch(partner(q, "husband"), partner(q, "wife")))));
        server.createContext("/api/match/taras", ex -> api(ex, q -> taras(new FamilyTaras(members(q)))));
        server.createContext("/api/people", ex -> saved(ex, savedPeople));
        server.createContext("/api/families", ex -> saved(ex, savedFamilies));
        server.setExecutor(Executors.newFixedThreadPool(4));
        server.start();
        return server;
    }

    // ---- Endpoints ----

    Map<String, Object> natal(NatalReading nr) {
        Map<String, Object> out = new LinkedHashMap<>();
        PadaReading padas = PadaReading.of(nr.chart());
        out.put("birthUtc", nr.birth().toString());
        Map<String, Object> lagna = ordered("sign", nr.chart().lagnaRashi().number(), "deg", round(nr.chart().lagna().degreeInSign(), 2),
                "nakshatra", padas.lagna().pada().nakshatra().name(), "pada", padas.lagna().pada().number());
        marks(lagna, padas.lagna());
        out.put("lagna", lagna);
        out.put("janma", janma(nr.chart().janmaNakshatra()));
        List<Object> houses = new ArrayList<>(12);
        for (Bhava b : nr.chart().bhavas()) {
            houses.add(ordered("house", b.number(), "sign", b.rashi().number(),
                    "lords", b.rashi().lords().stream().map(Enum::name).toList()));
        }
        out.put("houses", houses);
        List<Object> planets = new ArrayList<>();
        for (PlanetReading r : reader.planets(nr)) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("g", r.graha().name());
            m.put("lon", round(r.longitude().degrees(), 3));
            m.put("sign", r.longitude().rashi().number());
            m.put("deg", round(r.longitude().degreeInSign(), 2));
            m.put("house", r.house());
            m.put("retro", r.retrograde());
            m.put("nakshatra", r.longitude().nakshatra().name());
            m.put("pada", r.longitude().pada());
            marks(m, padas.grahas().get(r.graha()));
            m.put("natural", r.benefic() ? "BENEFIC" : "MALEFIC");
            m.put("functional", round(r.functional(), 3));
            m.put("yogakaraka", r.yogakaraka());
            m.put("dignity", r.dignity() == null ? null : r.dignity().name());
            m.put("owns", r.owns());
            m.put("e", round(r.strength(), 3));
            m.put("r", round(r.result(), 3));
            planets.add(m);
        }
        out.put("planets", planets);
        Map<String, Object> bav = new LinkedHashMap<>();
        for (Graha g : Graha.SEVEN) bav.put(g.name(), bySign(r -> nr.ashtakavarga().bav(g, r)));
        out.put("bav", bav);
        out.put("sav", bySign(r -> nr.ashtakavarga().sav(r)));
        out.put("drishti", drishti(nr.chart()));
        out.put("sources", ordered("vargottama", source(PadaReading.VARGOTTAMA), "pushkara", source(PadaReading.PUSHKARA),
                "gandanta", source(PadaReading.GANDANTA)));
        return out;
    }

    /** Whether the position's pada is vargottama or a Pushkara navamsa, and the gandanta it is in, if any. */
    private static void marks(Map<String, Object> m, PadaReading.Point p) {
        m.put("vargottama", p.vargottama());
        m.put("pushkara", p.pushkara());
        m.put("gandanta", p.gandanta() == null ? null : p.gandanta().name());
    }

    Map<String, Object> dasha(NatalReading nr, int depth) {
        if (depth < 1 || depth > 3) throw new IllegalArgumentException("depth must be 1, 2 or 3");
        List<Object> periods = new ArrayList<>();
        for (Dasa d : nr.dasha().mahadashas()) periods.add(period(d, depth));
        return ordered("birthLord", nr.dasha().birthLord().name(), "periods", periods);
    }

    Map<String, Object> activation(NatalReading nr, Instant at) {
        Activation a = reader.at(nr, at);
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
            rel.add(ordered("from", r.from().name(), "to", r.to().name(), "dist", r.distance(),
                    "reverse", r.reverseDistance(), "tone", r.tone().name(), "bias", r.bias()));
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
            m.put("deg", round(t.longitude().degreeInSign(), 3));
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
        Timeline t = reader.timeline(nr, months);
        List<Object> rows = new ArrayList<>(months);
        for (List<HouseHeat> month : t.houses()) {
            List<Object> row = new ArrayList<>(12);
            for (HouseHeat h : month) {
                row.add(List.of(round(h.dasha().activation(), 3), round(h.dasha().heat(), 3),
                        round(h.transit().activation(), 3), round(h.transit().heat(), 3)));
            }
            rows.add(row);
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("start", t.birth().toString());
        out.put("monthSeconds", Timeline.MONTH.getSeconds());
        out.put("houses", rows);
        return out;
    }

    static Map<String, Object> specialNakshatras(Chart c) {
        return ordered("lagna", special(SpecialReading.fromLagna(c)), "moon", special(SpecialReading.fromMoon(c)),
                "source", source(SpecialReading.SOURCE));
    }

    private static Map<String, Object> special(SpecialReading r) {
        List<Object> places = new ArrayList<>();
        for (SpecialReading.Place p : r.places()) {
            places.add(ordered("special", p.special().name(), "number", p.special().number(), "nakshatra", p.star().name(),
                    "houses", p.houses(), "lord", p.star().lord().name(), "planets", p.occupants().stream().map(Enum::name).toList(),
                    "significators", p.significators().stream().map(Enum::name).toList(), "basis", p.basis().name()));
        }
        return ordered("start", r.start().name(), "places", places);
    }

    static Map<String, Object> tithiPravesh(YearReading y) {
        Chart c = y.chart();
        List<Object> planets = new ArrayList<>();
        for (GrahaPosition p : c.positions().values()) {
            planets.add(ordered("g", p.graha().name(), "sign", p.rashi().number(), "deg", round(p.longitude().degreeInSign(), 2),
                    "house", c.houseOf(p.graha()), "retro", !p.graha().isNode() && p.retrograde()));
        }
        return ordered("year", y.pravesh().year(), "start", moment(y, y.pravesh().at()), "end", moment(y, y.next().at()),
                "previous", y.previous() == null ? null : moment(y, y.previous().at()),
                "choice", y.pravesh().choice().name(), "others", y.pravesh().others().stream().map(r -> moment(y, r.at())).toList(),
                "tithi", y.tithi().name(), "day", y.day() == null ? null : ordered("vara", y.day().vara().name(),
                        "lord", y.day().vara().lord().name(), "hora", y.day().hora(), "horaLord", y.day().horaLord().name()),
                "dayLord", y.dayLord() == null ? null : dayLord(y.dayLord()),
                "ruler", y.ruler() == null ? null : ruler(y.ruler()),
                "lagna", ordered("sign", c.lagnaRashi().number(), "deg", round(c.lagna().degreeInSign(), 2),
                        "birthHouse", y.lagnaInBirthChart()),
                "houses", y.houses().stream().map(HeatServer::house).toList(),
                "planets", planets, "source", source(TithiPravesh.SOURCE));
    }

    private static Map<String, Object> house(HouseReading h) {
        return ordered("house", h.house(), "sign", h.sign().number(), "lords", h.lords().stream().map(l -> ordered("g", l.graha().name(),
                "house", l.house(), "sign", l.sign().number(), "dignity", l.dignity() == null ? null : l.dignity().name(),
                "retro", l.retrograde())).toList());
    }

    private static Map<String, Object> dayLord(DayLord d) {
        return ordered("g", d.graha().name(), "house", d.house(), "sign", d.sign().number(), "source", source(DayLord.SOURCE));
    }

    private static Map<String, Object> ruler(Ruler r) {
        return ordered("g", r.graha().name(), "owns", r.owns(), "house", r.house(), "sign", r.position().rashi().number(),
                "dignity", r.dignity().name(), "retro", r.position().retrograde(), "source", source(Ruler.SOURCE));
    }

    /** An instant, and what a clock at the birthplace shows then. */
    private static Map<String, Object> moment(YearReading y, Instant at) {
        return ordered("utc", at.toString(), "local", y.birth().birthData().clock(at).truncatedTo(ChronoUnit.SECONDS).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
    }

    private List<Object> drishti(Chart c) {
        List<Object> out = new ArrayList<>();
        for (DrishtiReading d : reader.drishti(c)) {
            out.add(ordered("g", d.from().name(), "graha", d.graha().stream().map(a -> ordered("house", a.house(), "distance", a.distance(),
                    "strength", a.strength(), "full", a.isFull())).toList(), "rashi", d.rashi()));
        }
        return out;
    }

    static Map<String, Object> panchanga(Panchanga p) {
        return ordered("day", p.day() == null ? null : ordered("vara", p.day().vara().name(), "lord", p.day().vara().lord().name(),
                        "hora", p.day().hora(), "horaLord", p.day().horaLord().name()),
                "tithi", p.tithi().name(), "nakshatra", p.nakshatra().name(), "yoga", p.yoga().name(), "karana", p.karana().name());
    }

    static Map<String, Object> strength(StrengthReading r) {
        List<Object> shadbala = new ArrayList<>();
        for (Shadbala s : r.shadbala().values()) {
            shadbala.add(ordered("g", s.graha().name(), "ratio", round(s.ratio(), 2), "strong", s.isStrong(), "rupas", round(s.totalRupas(), 2),
                    "required", s.requiredRupas(),
                    "parts", ordered("sthana", v(s.sthana().total()), "dig", v(s.dig()), "kala", v(s.kala().total()), "chesta", v(s.chesta()),
                            "naisargika", v(s.naisargika()), "drik", v(s.drik())),
                    "sthana", ordered("uccha", v(s.sthana().uccha()), "saptavargaja", v(s.sthana().saptavargaja()), "ojayugma", v(s.sthana().ojayugma()),
                            "kendradi", v(s.sthana().kendradi()), "drekkana", v(s.sthana().drekkana())),
                    "kala", ordered("nathonnata", v(s.kala().nathonnata()), "paksha", v(s.kala().paksha()), "tribhaga", v(s.kala().tribhaga()),
                            "abda", v(s.kala().abda()), "masa", v(s.kala().masa()), "vara", v(s.kala().vara()), "hora", v(s.kala().hora()),
                            "ayana", v(s.kala().ayana()), "yuddha", v(s.kala().yuddha()))));
        }
        List<Object> states = new ArrayList<>();
        for (StrengthReading.State s : r.states()) {
            Afflictions a = s.afflictions();
            states.add(ordered("g", s.graha().name(), "roles", s.roles().stream().map(Enum::name).toList(), "combust", a.combustion().combust(),
                    "papaKartari", a.kartari().papa(), "shubhaKartari", a.kartari().shubha(), "maranaKaraka", a.mks().inMks(),
                    "kendradhipati", a.kendradhipati().present(), "grahana", a.grahana().present(),
                    "debilitated", s.neechaBhanga().debilitated(), "cancelled", s.neechaBhanga().cancelled()));
        }
        return ordered("shadbala", shadbala, "states", states,
                "mahapurusha", r.yogas().mahapurusha().stream().map(y -> ordered("yoga", y.name().name(), "g", y.graha().name(), "house", y.house(),
                        "exalted", y.exalted(), "formed", y.formed())).toList(),
                "variantFrom", Graha.MOON.name(), "karakamsa", r.karakas().karakamsa().number());
    }

    /** Virupas, to a tenth. */
    private static double v(double virupas) {
        return round(virupas, 1);
    }

    static Map<String, Object> vargas(List<VargaChart> all) {
        return ordered("vargas", all.stream().map(c -> ordered("varga", c.varga().name(), "name", c.varga().sanskrit, "lagna", c.lagna().number(),
                "houses", IntStream.rangeClosed(1, 12).mapToObj(h -> ordered("house", h, "sign", c.rashiOf(h).number())).toList(),
                "planets", Arrays.stream(Graha.values()).map(g -> ordered("g", g.name(), "sign", c.sign(g).number(), "house", c.houseOf(g))).toList())).toList());
    }

    static Map<String, Object> sadeSati(List<SadeSati> all) {
        return ordered("sadeSati", all.stream().map(s -> ordered("start", s.start().toString(), "end", s.end().toString(),
                "phases", s.phases().stream().map(HeatServer::phase).toList())).toList());
    }

    private static Map<String, Object> phase(SadeSati.Phase p) {
        return ordered("fromMoon", p.fromMoon(), "sign", p.sign().number(), "start", p.start().toString(), "end", p.end().toString());
    }

    /** The owner's events of a saved chart, each with what ran then. Real people's data: no CORS header, like the saved charts. */
    private void events(HttpExchange ex) throws IOException {
        if (!"GET".equals(ex.getRequestMethod())) {
            send(ex, 405, Map.of("error", "use GET"), false);
            return;
        }
        try {
            String name = required(query(ex.getRequestURI().getRawQuery()), "name").strip();
            PeopleStore.Person who = people.list().stream().filter(p -> p.name().equalsIgnoreCase(name)).findFirst().orElse(null);
            if (who == null) {
                send(ex, 404, Map.of("error", "no saved chart is called " + name), false);
                return;
            }
            NatalReading nr = read(Map.of("date", who.date(), "time", who.time(), "tz", who.tz(), "lat", who.lat(), "lon", who.lon()));
            List<EventStore.Event> all = events.of(who.name());
            List<SadeSati> sadeSatis = all.isEmpty() ? List.of() : reader.sadeSati(nr);
            ZoneId zone = ZoneId.of(who.tz());
            send(ex, 200, ordered("name", who.name(), "events", all.stream().map(e -> event(nr, sadeSatis, zone, e)).toList()), false);
        } catch (IOException e) {
            send(ex, 500, Map.of("error", String.valueOf(e.getMessage())), false);
        } catch (RuntimeException e) {
            send(ex, 400, Map.of("error", String.valueOf(e.getMessage())), false);
        }
    }

    private Map<String, Object> event(NatalReading nr, List<SadeSati> sadeSatis, ZoneId zone, EventStore.Event e) {
        Map<String, Object> m = ordered("date", e.date() == null ? null : e.date().toString(), "precision", e.precision().name(), "text", e.text(),
                "houses", e.houses(), "also", e.also());
        if (e.date() == null || e.to(zone).isBefore(nr.birth())) return m;
        SpanReading r = reader.during(nr, sadeSatis, e.from(zone), e.to(zone));
        m.put("from", e.from(zone).toString());
        m.put("antardashas", r.antardashas().stream().map(HeatServer::lords).toList());
        m.put("pratyantardashas", r.pratyantardashas().stream().map(HeatServer::lords).toList());
        m.put("slow", r.slow().stream().map(t -> ordered("g", t.graha().name(), "sign", t.longitude().rashi().number(),
                "house", t.houseFromLagna(), "retro", t.retrograde())).toList());
        m.put("sadeSati", r.sadeSati().stream().map(SadeSati.Phase::fromMoon).distinct().toList());
        return m;
    }

    private static List<String> lords(Dasa d) {
        return d.lords().stream().map(Enum::name).toList();
    }

    static Map<String, Object> nadi(NadiMatch m) {
        return ordered("husband", janma(m.husband()), "wife", janma(m.wife()), "balanced", m.balanced(),
                "dominance", m.dominance() == null ? null : m.dominance().name(),
                "effects", m.effects().stream().map(Enum::name).toList(), "source", source(NadiMatch.SOURCE));
    }

    static Map<String, Object> taras(FamilyTaras f) {
        List<Object> relations = new ArrayList<>();
        for (FamilyTaras.Pair p : f.pairs()) {
            TaraRelation r = p.relation();
            relations.add(ordered("from", p.from(), "to", p.to(), "tara", r.tara().name(), "manner", r.manner().name(),
                    "tone", r.tone().name(), "childEffect", r.childEffect() == null ? null : r.childEffect().name()));
        }
        return ordered("members", f.members().stream().map(m -> ordered("role", m.role().name(), "janma", janma(m.janma()))).toList(),
                "relations", relations, "source", source(FamilyTaras.SOURCE));
    }

    /** Where a canonical result's rule comes from: the book, for whoever receives it, and our own record of the rule. */
    static Map<String, Object> source(Citation c) {
        return ordered("author", c.work().author(), "title", c.work().title(), "edition", c.work().edition(),
                "section", c.section(), "pages", c.pages(), "after", c.after(), "text", c.text(), "rule", c.rule(), "note", c.note());
    }

    private static Map<String, Object> janma(Nakshatra n) {
        return ordered("nakshatra", n.name(), "nadi", n.nadi().name());
    }

    /** Whoever is given of husband, wife, child.1, child.2, ..., in that order. */
    private List<Member> members(Map<String, String> q) {
        List<Member> out = new ArrayList<>();
        if (given(q, "husband")) out.add(Member.of(Role.HUSBAND, partner(q, "husband").chart()));
        if (given(q, "wife")) out.add(Member.of(Role.WIFE, partner(q, "wife").chart()));
        for (int i = 1; given(q, "child." + i); i++) {
            if (i > MAX_CHILDREN) throw new IllegalArgumentException("more than " + MAX_CHILDREN + " children");
            out.add(Member.of(Role.CHILD, partner(q, "child." + i).chart()));
        }
        return out;
    }

    private static boolean given(Map<String, String> q, String who) {
        return q.keySet().stream().anyMatch(k -> k.startsWith(who + "."));
    }

    /** One member's birth, from the parameters that begin with {@code who} and a dot. Errors say whose birth it is. */
    private NatalReading partner(Map<String, String> q, String who) {
        Map<String, String> birth = new HashMap<>();
        q.forEach((k, v) -> {
            if (k.startsWith(who + ".")) birth.put(k.substring(who.length() + 1), v);
        });
        try {
            return read(birth);
        } catch (SwissEphException e) {
            throw e;
        } catch (RuntimeException e) {
            throw new IllegalArgumentException(who + ": " + e.getMessage(), e);
        }
    }

    // ---- Saved charts and families ----

    /** A saved list as it is served: the same requests for charts and for families. */
    private interface Saved {
        Map<String, Object> list() throws IOException;

        Map<String, Object> save(Map<String, String> q) throws IOException;

        boolean delete(String name) throws IOException;

        /** "chart" or "family", for messages. */
        String what();
    }

    /** A change that is refused because something else depends on what it would change. */
    private static final class InUse extends RuntimeException {
        InUse(String message) {
            super(message);
        }
    }

    private final Saved savedPeople = new Saved() {
        @Override
        public Map<String, Object> list() throws IOException {
            return Map.of("people", people.list().stream().map(PeopleStore.Person::json).toList());
        }

        @Override
        public Map<String, Object> save(Map<String, String> q) throws IOException {
            PeopleStore.Person person = person(q);
            people.save(person);
            return person.json();
        }

        @Override
        public boolean delete(String name) throws IOException {
            for (FamilyStore.Family f : families.list()) {
                if (f.has(name)) throw new InUse(name + " is in the family " + f.name() + ": take them out of it, or delete the family, first");
            }
            return people.delete(name);
        }

        @Override
        public String what() {
            return "chart";
        }
    };

    private final Saved savedFamilies = new Saved() {
        @Override
        public Map<String, Object> list() throws IOException {
            return Map.of("families", families.list().stream().map(FamilyStore.Family::json).toList());
        }

        @Override
        public Map<String, Object> save(Map<String, String> q) throws IOException {
            FamilyStore.Family family = family(q);
            families.save(family);
            return family.json();
        }

        @Override
        public boolean delete(String name) throws IOException {
            return families.delete(name);
        }

        @Override
        public String what() {
            return "family";
        }
    };

    private void saved(HttpExchange ex, Saved s) throws IOException {
        String method = ex.getRequestMethod();
        try {
            if ("GET".equals(method)) {
                send(ex, 200, s.list(), false);
                return;
            }
            if (!"POST".equals(method) && !"DELETE".equals(method)) {
                send(ex, 405, Map.of("error", "use GET, POST or DELETE"), false);
                return;
            }
            if (!"1".equals(ex.getRequestHeaders().getFirst(CHANGE_HEADER))) {
                send(ex, 403, Map.of("error", "changes need the header " + CHANGE_HEADER + ": 1"), false);
                return;
            }
            synchronized (people) {   // a family and its members' charts change one at a time
                if ("POST".equals(method)) {
                    byte[] body;
                    try (InputStream in = ex.getRequestBody()) {
                        body = in.readNBytes(MAX_BODY + 1);
                    }
                    if (body.length > MAX_BODY) throw new IllegalArgumentException("the request is too long");
                    send(ex, 200, s.save(query(new String(body, StandardCharsets.UTF_8))), false);
                } else {
                    String name = required(query(ex.getRequestURI().getRawQuery()), "name").strip();
                    if (s.delete(name)) send(ex, 200, Map.of("deleted", name), false);
                    else send(ex, 404, Map.of("error", "no saved " + s.what() + " is called " + name), false);
                }
            }
        } catch (SwissEphException e) {
            send(ex, 422, Map.of("error", e.getMessage()), false);
        } catch (InUse e) {
            send(ex, 409, Map.of("error", e.getMessage()), false);
        } catch (IOException e) {
            send(ex, 500, Map.of("error", "could not read or write the saved list: " + e.getMessage()), false);
        } catch (RuntimeException e) {
            send(ex, 400, Map.of("error", String.valueOf(e.getMessage())), false);
        }
    }

    /** Checks a family to save: a usable name, and members who are saved charts, each in it once. */
    private FamilyStore.Family family(Map<String, String> q) throws IOException {
        String name = name(q);
        List<String> known = people.list().stream().map(PeopleStore.Person::name).toList();
        List<String> children = new ArrayList<>();
        for (int i = 1; q.containsKey("child." + i); i++) children.add(member(q, "child." + i, known));
        if (children.size() > MAX_CHILDREN) throw new IllegalArgumentException("more than " + MAX_CHILDREN + " children");
        FamilyStore.Family f = new FamilyStore.Family(name, q.containsKey("husband") ? member(q, "husband", known) : null,
                q.containsKey("wife") ? member(q, "wife", known) : null, children);
        if (f.members().isEmpty()) throw new IllegalArgumentException("a family needs at least one member");
        for (String m : f.members()) {
            if (f.members().stream().filter(m::equals).count() > 1) throw new IllegalArgumentException(m + " is in the family twice");
        }
        return f;
    }

    /** The saved chart's own spelling of the name given for this member. */
    private static String member(Map<String, String> q, String who, List<String> known) {
        String given = required(q, who).strip();
        return known.stream().filter(given::equalsIgnoreCase).findFirst()
                .orElseThrow(() -> new IllegalArgumentException(who + ": no saved chart is called " + given));
    }

    private static String name(Map<String, String> q) {
        String name = required(q, "name").strip();
        if (name.length() > MAX_NAME) throw new IllegalArgumentException("name is longer than " + MAX_NAME + " characters");
        if (name.chars().anyMatch(Character::isISOControl)) throw new IllegalArgumentException("tabs and line breaks are not allowed");
        return name;
    }

    /** Checks a chart to save: a usable name, and birth details the chart can actually be built from. */
    PeopleStore.Person person(Map<String, String> q) {
        String name = name(q);
        String[] keys = {"date", "time", "tz", "lat", "lon"};
        String[] v = new String[keys.length];
        for (int i = 0; i < keys.length; i++) v[i] = required(q, keys[i]).strip();
        for (String s : v) {
            if (s.chars().anyMatch(Character::isISOControl)) throw new IllegalArgumentException("tabs and line breaks are not allowed");
        }
        Map<String, String> birth = new HashMap<>();
        for (int i = 0; i < keys.length; i++) birth.put(keys[i], v[i]);
        read(birth);   // throws on a bad date, time, zone or place
        return new PeopleStore.Person(name, v[0], v[1], v[2], v[3], v[4]);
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
        m.put("tone", l.tone().name());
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
                required(q, "tz"), Coordinates.latitude(required(q, "lat")), Coordinates.longitude(required(q, "lon")), null);
        String key = b.date() + "|" + b.time() + "|" + b.timeZone() + "|" + b.latitude() + "|" + b.longitude();
        synchronized (cache) {
            NatalReading nr = cache.get(key);
            if (nr != null) return nr;
        }
        NatalReading nr = reader.read(b);
        synchronized (cache) {
            cache.put(key, nr);
        }
        return nr;
    }

    static Instant instant(String s) {
        return s.length() == 10 ? Instant.parse(s + "T12:00:00Z") : Instant.parse(s);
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
            byte[] bytes = PageReference.into(new String(in.readAllBytes(), StandardCharsets.UTF_8))
                    .getBytes(StandardCharsets.UTF_8);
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
        send(ex, status, body, true);
    }

    /** @param open whether any web page may read the response (CORS); false for the saved charts. */
    private static void send(HttpExchange ex, int status, Map<String, ?> body, boolean open) throws IOException {
        byte[] bytes = Json.write(new LinkedHashMap<>(body)).getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        if (open) ex.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        else ex.getResponseHeaders().set("Cache-Control", "no-store");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }
}
