package guravenamah.jyotish.calc.impl;

import guravenamah.jyotish.calc.AshtakavargaCalculator;
import guravenamah.jyotish.calc.ChartBuilder;
import guravenamah.jyotish.calc.TransitCalculator;
import guravenamah.jyotish.model.Ashtakavarga;
import guravenamah.jyotish.model.BirthData;
import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.GrahaPosition;
import guravenamah.jyotish.model.Rashi;
import guravenamah.jyotish.model.Transit;
import guravenamah.jyotish.model.TransitEvent;
import guravenamah.jyotish.model.TransitEvent.Kind;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Gochara positions from the same ephemeris and conventions as the natal chart. Ingresses and stations are found
 * on a 6-hour grid, then bisected to under a minute.
 */
public final class ParashariTransitCalculator implements TransitCalculator {
    /** Orb for "transiting over a natal graha", in degrees, same sign only [Invented]. */
    public static final double CONJUNCTION_ORB = 3.0;
    private static final Duration STEP = Duration.ofHours(6);
    private static final Duration PRECISION = Duration.ofMinutes(1);

    private final ChartBuilder charts;
    private final AshtakavargaCalculator ashtakavarga;

    public ParashariTransitCalculator(ChartBuilder charts, AshtakavargaCalculator ashtakavarga) {
        this.charts = charts;
        this.ashtakavarga = ashtakavarga;
    }

    @Override
    public List<Transit> transits(Chart natal, Instant when) {
        Chart sky = sky(when);
        Ashtakavarga av = ashtakavarga.ashtakavarga(natal);
        Rashi moon = natal.position(Graha.MOON).rashi();
        List<Transit> out = new ArrayList<>();
        for (Graha g : Graha.values()) {
            GrahaPosition p = sky.position(g);
            Rashi s = p.rashi();
            List<Graha> over = new ArrayList<>();
            for (Graha n : Graha.values()) {
                GrahaPosition np = natal.position(n);
                if (np.rashi() == s && Math.abs(np.longitude().degreeInSign() - p.longitude().degreeInSign()) <= CONJUNCTION_ORB) {
                    over.add(n);
                }
            }
            out.add(new Transit(when, g, p.longitude(), !g.isNode() && p.retrograde(), natal.houseOf(s),
                    Math.floorMod(s.ordinal() - moon.ordinal(), 12) + 1, g.isNode() ? -1 : av.bav(g, s), av.sav(s),
                    List.copyOf(over)));
        }
        return List.copyOf(out);
    }

    @Override
    public List<TransitEvent> events(Instant from, Instant to) {
        List<TransitEvent> out = new ArrayList<>();
        Chart prev = sky(from);
        for (Instant t = from.plus(STEP); !t.isAfter(to.plus(STEP)); t = t.plus(STEP)) {
            Instant a = t.minus(STEP);
            Chart cur = sky(t);
            for (Graha g : Graha.values()) {
                if (g == Graha.MOON) continue;
                GrahaPosition p0 = prev.position(g), p1 = cur.position(g);
                if (p0.rashi() != p1.rashi()) {
                    Instant at = bisect(a, t, x -> sky(x).position(g).rashi() != p0.rashi());
                    if (!at.isAfter(to)) {
                        GrahaPosition p = sky(at).position(g);
                        out.add(new TransitEvent(at, g, Kind.INGRESS, p.rashi(), p.longitude().degreeInSign()));
                    }
                }
                if (!g.isNode() && p0.retrograde() != p1.retrograde()) {
                    boolean wasRetro = p0.retrograde();
                    Instant at = bisect(a, t, x -> sky(x).position(g).retrograde() != wasRetro);
                    if (!at.isAfter(to)) {
                        GrahaPosition p = sky(at).position(g);
                        out.add(new TransitEvent(at, g, wasRetro ? Kind.STATION_DIRECT : Kind.STATION_RETROGRADE,
                                p.rashi(), p.longitude().degreeInSign()));
                    }
                }
            }
            prev = cur;
        }
        out.sort(Comparator.comparing(TransitEvent::when));
        return List.copyOf(out);
    }

    /** First instant in (a, b] where the test holds, given it fails at a and holds at b. */
    private static Instant bisect(Instant a, Instant b, java.util.function.Predicate<Instant> changed) {
        while (Duration.between(a, b).compareTo(PRECISION) > 0) {
            Instant mid = a.plus(Duration.between(a, b).dividedBy(2));
            if (changed.test(mid)) b = mid; else a = mid;
        }
        return b;
    }

    /** Geocentric positions do not depend on the observer's place, so the chart is built at 0°N 0°E in UTC. */
    private Chart sky(Instant when) {
        LocalDateTime t = LocalDateTime.ofInstant(when, ZoneOffset.UTC);
        return charts.build(new BirthData("transit", t.toLocalDate(), t.toLocalTime(), "UTC", 0, 0, null));
    }
}
