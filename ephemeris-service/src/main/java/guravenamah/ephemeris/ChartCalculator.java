package guravenamah.ephemeris;

import guravenamah.jyotish.model.Graha;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** Turns birth data into sidereal positions with the Swiss Ephemeris. */
public final class ChartCalculator {
    /** Range covered by the bundled sepl_18/semo_18 files. */
    public static final LocalDate MIN_DATE = LocalDate.of(1800, 1, 1);
    public static final LocalDate MAX_DATE = LocalDate.of(2399, 12, 31);

    /** The Swiss Ephemeris body for Sun to Saturn. The nodes depend on the request (mean or true). */
    public static int swissId(Graha g) {
        return switch (g) {
            case SUN -> SwissEph.SUN; case MOON -> SwissEph.MOON; case MARS -> SwissEph.MARS;
            case MERCURY -> SwissEph.MERCURY; case JUPITER -> SwissEph.JUPITER; case VENUS -> SwissEph.VENUS;
            case SATURN -> SwissEph.SATURN; case RAHU, KETU -> throw new IllegalArgumentException(g.name());
        };
    }

    public Chart compute(ChartRequest req) {
        LocalDateTime local = LocalDateTime.of(req.date(), req.time());
        Duration offset = offset(req, local);
        LocalDateTime utc = local.minus(offset);
        if (utc.toLocalDate().isBefore(MIN_DATE) || utc.toLocalDate().isAfter(MAX_DATE)) {
            throw new SwissEphException("Date outside the supported range " + MIN_DATE + " to " + MAX_DATE);
        }
        double hour = utc.getHour() + utc.getMinute() / 60.0 + (utc.getSecond() + utc.getNano() / 1e9) / 3600.0;
        double jd = SwissEph.julianDay(utc.getYear(), utc.getMonthValue(), utc.getDayOfMonth(), hour);

        int sid = req.ayanamsa().sidMode;
        int flags = SwissEph.FLG_SWIEPH | SwissEph.FLG_SPEED | SwissEph.FLG_SIDEREAL;
        double aya = SwissEph.ayanamsaUt(jd, SwissEph.FLG_SWIEPH, sid);

        List<Chart.Body> planets = new ArrayList<>();
        for (Graha g : Graha.SEVEN) planets.add(body(g, jd, swissId(g), flags, sid));
        Chart.Body rahu = body(Graha.RAHU, jd, req.trueNode() ? SwissEph.TRUE_NODE : SwissEph.MEAN_NODE, flags, sid);
        planets.add(rahu);
        planets.add(new Chart.Body(Graha.KETU, Zodiac.norm(rahu.longitude() + 180), Zodiac.norm(rahu.tropicalLongitude() + 180),
                -rahu.latitude(), rahu.speed(), rahu.distanceAu()));

        double[] h = SwissEph.houses(jd, SwissEph.FLG_SIDEREAL, sid, req.latitude(), req.longitude(), req.houseSystem());
        double[] tropH = SwissEph.houses(jd, 0, sid, req.latitude(), req.longitude(), 'W');
        double asc = h[13];
        double[] cusps = new double[12];
        System.arraycopy(h, 1, cusps, 0, 12);
        Chart.Body lagna = new Chart.Body(null, asc, tropH[13], 0, 0, 0);

        String utcText = utc.atOffset(ZoneOffset.UTC).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
        return new Chart(req, utcText, formatOffset(offset), jd, SwissEph.version(), aya, lagna, planets,
                req.houseSystem(), cusps, h[14]);
    }

    private static Chart.Body body(Graha g, double jd, int ipl, int flags, int sid) {
        double[] x = SwissEph.calcUt(jd, ipl, flags, sid);
        if (((int) x[6] & SwissEph.FLG_SWIEPH) == 0) {
            throw new SwissEphException("Swiss Ephemeris data file not used for " + g.western()
                    + " (fell back to another ephemeris); check the ephemeris path");
        }
        double[] t = SwissEph.calcUt(jd, ipl, SwissEph.FLG_SWIEPH, sid);
        return new Chart.Body(g, x[0], t[0], x[1], x[3], x[2]);
    }

    /**
     * Sunrise on a civil date, in local time of the given zone.
     *
     * @param hinduRising true: centre of the Sun's disc on the horizon, no refraction (traditional Hindu rule);
     *                    false: upper limb with standard refraction (almanac sunrise)
     */
    public LocalDateTime sunrise(LocalDate date, String timeZone, double lat, double lon, boolean hinduRising) {
        ChartRequest probe = ChartRequest.of(date, java.time.LocalTime.MIDNIGHT, timeZone, lat, lon);
        Duration off = offset(probe, date.atStartOfDay());
        LocalDateTime utcMidnight = date.atStartOfDay().minus(off);
        double h = utcMidnight.getHour() + utcMidnight.getMinute() / 60.0 + utcMidnight.getSecond() / 3600.0;
        double jd0 = SwissEph.julianDay(utcMidnight.getYear(), utcMidnight.getMonthValue(), utcMidnight.getDayOfMonth(), h);
        int rsmi = SwissEph.CALC_RISE | (hinduRising ? (256 | 512 | 128) : 0);
        double jd = SwissEph.riseTrans(jd0, SwissEph.SUN, rsmi, lon, lat, 0);
        if (Double.isNaN(jd)) throw new SwissEphException("Sun does not rise on " + date + " at this latitude");
        long millis = Math.round((jd - 2440587.5) * 86_400_000.0);
        return LocalDateTime.ofEpochSecond(Math.floorDiv(millis, 1000), (int) Math.floorMod(millis, 1000) * 1_000_000,
                ZoneOffset.UTC).plus(off);
    }

    /** UTC offset that applies at the given local time. */
    static Duration offset(ChartRequest req, LocalDateTime local) {
        String tz = req.timeZone() == null ? "" : req.timeZone().trim();
        if (tz.equalsIgnoreCase("LMT")) {
            return Duration.ofMillis(Math.round(req.longitude() / 15.0 * 3_600_000.0));
        }
        if (tz.isEmpty()) {
            throw new IllegalArgumentException("timeZone is required (IANA id such as Asia/Kolkata, +05:30, or LMT)");
        }
        ZoneId zone = ZoneId.of(tz);
        ZonedDateTime z = local.atZone(zone);
        return Duration.ofSeconds(z.getOffset().getTotalSeconds());
    }

    static String formatOffset(Duration d) {
        long s = Math.abs(d.getSeconds());
        String sign = d.isNegative() ? "-" : "+";
        return String.format("%s%02d:%02d:%02d", sign, s / 3600, (s % 3600) / 60, s % 60);
    }
}
