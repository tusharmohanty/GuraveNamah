package guravenamah.ephemeris;

/** Degree arithmetic and formatting. Signs, nakshatras and padas come from {@link guravenamah.jyotish.model.Longitude}. */
public final class Zodiac {
    private Zodiac() {
    }

    public static double norm(double deg) {
        double d = deg % 360.0;
        return d < 0 ? d + 360.0 : d;
    }

    /** Degrees-minutes-seconds, seconds rounded, e.g. 7°12'18". */
    public static String dms(double deg) {
        long total = Math.round(Math.abs(deg) * 3600.0);
        long d = total / 3600, m = (total % 3600) / 60, s = total % 60;
        return (deg < 0 ? "-" : "") + d + "°" + String.format("%02d'%02d\"", m, s);
    }
}
