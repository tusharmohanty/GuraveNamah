package guravenamah.jyotish;

import guravenamah.ephemeris.SwissEph;
import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.GrahaPosition;
import guravenamah.jyotish.model.Longitude;
import guravenamah.jyotish.model.Rashi;

import java.nio.file.Path;
import java.util.EnumMap;
import java.util.Map;

/** Test helpers: charts from fixed longitudes (no ephemeris), and native-library loading. */
public final class Charts {
    private static boolean nativeLoaded;

    private Charts() {
    }

    public static synchronized void loadNative() {
        if (!nativeLoaded) {
            SwissEph.init(Path.of(System.getProperty("swe.lib")), Path.of(System.getProperty("swe.ephe")));
            nativeLoaded = true;
        }
    }

    /** Builder: lagna plus any grahas; grahas not set are parked at 1° of the 12th house. */
    public static final class Fixed {
        private final Longitude lagna;
        private final Map<Graha, GrahaPosition> pos = new EnumMap<>(Graha.class);

        Fixed(Rashi lagna, double deg) {
            this.lagna = Longitude.of(lagna, deg);
            for (Graha g : Graha.values()) put(g, lagna.plus(12), 1, g.isNode() ? -0.05 : 1);
        }

        public Fixed put(Graha g, Rashi r, double deg) {
            return put(g, r, deg, g.isNode() ? -0.05 : 1);
        }

        public Fixed put(Graha g, Rashi r, double deg, double speed) {
            pos.put(g, new GrahaPosition(g, Longitude.of(r, deg), speed, 0));
            return this;
        }

        public Chart chart() {
            return new Chart(null, 0, lagna, pos);
        }
    }

    public static Fixed lagna(Rashi r, double deg) {
        return new Fixed(r, deg);
    }
}
