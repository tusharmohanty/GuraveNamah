package guravenamah.jyotish.rules;

import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.Lordship.FunctionalNature;
import guravenamah.jyotish.model.Rashi;

import java.util.EnumMap;
import java.util.Map;

import static guravenamah.jyotish.model.Graha.*;
import static guravenamah.jyotish.model.Lordship.FunctionalNature.*;

/**
 * Functional nature per lagna as Parashara states it, BPHS ch. 34 vv. 19-44 (rulebook table, verified).
 * Only grahas the verses name are listed; anything else is derived from the general rules of vv. 1-17.
 */
public final class FunctionalNatureRules {
    private static final Map<Rashi, Map<Graha, FunctionalNature>> TABLE = new EnumMap<>(Rashi.class);

    static {
        row(Rashi.ARIES, "19-22", new Graha[]{JUPITER, SUN}, new Graha[]{SATURN, MERCURY, VENUS}, new Graha[]{MARS});
        row(Rashi.TAURUS, "23-24", new Graha[]{SATURN, SUN}, new Graha[]{JUPITER, VENUS, MOON, MERCURY}, new Graha[]{});
        row(Rashi.GEMINI, "25-26", new Graha[]{VENUS}, new Graha[]{MARS, JUPITER, SUN}, new Graha[]{});
        row(Rashi.CANCER, "27-28", new Graha[]{MARS, JUPITER, MOON}, new Graha[]{VENUS, MERCURY}, new Graha[]{});
        row(Rashi.LEO, "29-30", new Graha[]{MARS, JUPITER, SUN}, new Graha[]{MERCURY, VENUS, SATURN}, new Graha[]{});
        row(Rashi.VIRGO, "31-32", new Graha[]{MERCURY, VENUS}, new Graha[]{MARS, JUPITER, MOON}, new Graha[]{});
        row(Rashi.LIBRA, "33-34", new Graha[]{SATURN, MERCURY}, new Graha[]{JUPITER, SUN, MARS}, new Graha[]{VENUS});
        row(Rashi.SCORPIO, "35-36", new Graha[]{JUPITER, MOON}, new Graha[]{VENUS, MERCURY, SATURN}, new Graha[]{MARS});
        row(Rashi.SAGITTARIUS, "37-38", new Graha[]{MARS, SUN}, new Graha[]{VENUS}, new Graha[]{JUPITER});
        row(Rashi.CAPRICORN, "39-40", new Graha[]{VENUS, MERCURY}, new Graha[]{MARS, JUPITER, MOON}, new Graha[]{SUN});
        row(Rashi.AQUARIUS, "41-42", new Graha[]{VENUS, SATURN}, new Graha[]{JUPITER, MOON, MARS}, new Graha[]{});
        TABLE.get(Rashi.AQUARIUS).put(MERCURY, MIXED);
        row(Rashi.PISCES, "43-44", new Graha[]{MARS, MOON}, new Graha[]{SATURN, VENUS, SUN, MERCURY}, new Graha[]{});
    }

    private FunctionalNatureRules() {
    }

    private static void row(Rashi lagna, String verses, Graha[] good, Graha[] bad, Graha[] neutral) {
        Map<Graha, FunctionalNature> m = new EnumMap<>(Graha.class);
        for (Graha g : good) m.put(g, BENEFIC);
        for (Graha g : bad) m.put(g, MALEFIC);
        for (Graha g : neutral) m.put(g, NEUTRAL);
        TABLE.put(lagna, m);
    }

    /** The verse verdict, or null when the verses do not name this graha for this lagna. */
    public static FunctionalNature stated(Rashi lagna, Graha g) {
        return TABLE.get(lagna).get(g);
    }
}
