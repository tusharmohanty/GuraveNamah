package guravenamah.ephemeris;

import java.util.Locale;

/** Sidereal modes exposed by the service. Values are Swiss Ephemeris SE_SIDM_* constants. */
public enum Ayanamsa {
    /** Lahiri as defined by the Indian Calendar Reform Committee (Swiss default Lahiri, SE_SIDM_LAHIRI). */
    LAHIRI(1),
    /** Spica always exactly at 180 deg ("true Chitrapaksha"). */
    TRUE_CHITRA(27),
    LAHIRI_1940(43),
    LAHIRI_VP285(44),
    LAHIRI_ICRC(46),
    RAMAN(3),
    KRISHNAMURTI(5);

    public final int sidMode;

    Ayanamsa(int sidMode) {
        this.sidMode = sidMode;
    }

    public static Ayanamsa parse(String s) {
        if (s == null || s.isBlank()) {
            return LAHIRI;
        }
        return valueOf(s.trim().toUpperCase(Locale.ROOT).replace('-', '_'));
    }
}
