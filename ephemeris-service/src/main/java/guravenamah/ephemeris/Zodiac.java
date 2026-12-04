package guravenamah.ephemeris;

/** Sign and nakshatra lookup for a sidereal longitude. */
public final class Zodiac {
    public static final String[] SIGNS = {"Aries", "Taurus", "Gemini", "Cancer", "Leo", "Virgo",
            "Libra", "Scorpio", "Sagittarius", "Capricorn", "Aquarius", "Pisces"};
    public static final String[] RASHIS = {"Mesha", "Vrishabha", "Mithuna", "Karka", "Simha", "Kanya",
            "Tula", "Vrishchika", "Dhanu", "Makara", "Kumbha", "Meena"};
    public static final String[] NAKSHATRAS = {"Ashwini", "Bharani", "Krittika", "Rohini", "Mrigashira",
            "Ardra", "Punarvasu", "Pushya", "Ashlesha", "Magha", "Purva Phalguni", "Uttara Phalguni",
            "Hasta", "Chitra", "Swati", "Vishakha", "Anuradha", "Jyeshtha", "Mula", "Purva Ashadha",
            "Uttara Ashadha", "Shravana", "Dhanishta", "Shatabhisha", "Purva Bhadrapada",
            "Uttara Bhadrapada", "Revati"};
    /** Vimshottari lords in nakshatra order (Ashwini = Ketu, repeating every 9). */
    public static final String[] NAKSHATRA_LORDS = {"Ketu", "Venus", "Sun", "Moon", "Mars", "Rahu",
            "Jupiter", "Saturn", "Mercury"};

    private static final double NAK_SPAN = 360.0 / 27.0;

    private Zodiac() {
    }

    public static double norm(double deg) {
        double d = deg % 360.0;
        return d < 0 ? d + 360.0 : d;
    }

    public static int signIndex(double lon) {
        return (int) Math.floor(norm(lon) / 30.0) % 12;
    }

    public static int nakshatraIndex(double lon) {
        return (int) Math.floor(norm(lon) / NAK_SPAN) % 27;
    }

    public static int pada(double lon) {
        double within = norm(lon) - nakshatraIndex(lon) * NAK_SPAN;
        return Math.min(4, (int) Math.floor(within / (NAK_SPAN / 4.0)) + 1);
    }

    /** Navamsa (D9) sign index: each sign has nine 3°20' parts, counted on continuously from Aries. */
    public static int navamsaSignIndex(double lon) {
        return (int) Math.floor(norm(lon) * 9.0 / 30.0) % 12;
    }

    /** Degrees-minutes-seconds, seconds rounded, e.g. 7°12'18". */
    public static String dms(double deg) {
        long total = Math.round(Math.abs(deg) * 3600.0);
        long d = total / 3600, m = (total % 3600) / 60, s = total % 60;
        return (deg < 0 ? "-" : "") + d + "°" + String.format("%02d'%02d\"", m, s);
    }
}
