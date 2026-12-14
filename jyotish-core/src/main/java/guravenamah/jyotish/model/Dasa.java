package guravenamah.jyotish.model;

import java.time.Instant;
import java.util.List;

/**
 * One dasha period. Level 1 = mahadasha, 2 = antardasha (bhukti), 3 = pratyantardasha.
 * Times are Julian days (UT); {@link #start()} and {@link #end()} give them as instants.
 *
 * @param lords   the lord chain from mahadasha down to this period, e.g. [VENUS, SUN] for Venus-Sun
 * @param years   length in dasha years
 * @param sub     the next level's periods, empty below the requested depth
 */
public record Dasa(List<Graha> lords, double startJd, double endJd, double years, List<Dasa> sub) {

    public Graha lord() {
        return lords.get(lords.size() - 1);
    }

    public int level() {
        return lords.size();
    }

    public Instant start() {
        return toInstant(startJd);
    }

    public Instant end() {
        return toInstant(endJd);
    }

    public boolean contains(double jd) {
        return jd >= startJd && jd < endJd;
    }

    /** A Julian day (UT) as an instant. */
    public static Instant toInstant(double jd) {
        double seconds = (jd - 2440587.5) * 86400.0;
        return Instant.ofEpochMilli(Math.round(seconds * 1000));
    }
}
