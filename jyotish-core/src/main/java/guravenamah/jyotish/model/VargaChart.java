package guravenamah.jyotish.model;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

/** A divisional chart: only signs matter, so it holds the lagna's and each graha's varga sign. */
public record VargaChart(Varga varga, Rashi lagna, Map<Graha, Rashi> signs) {
    public VargaChart {
        signs = Collections.unmodifiableMap(new EnumMap<>(signs));
    }

    public Rashi sign(Graha g) {
        return signs.get(g);
    }

    /** The sign in a house of this chart, 1..12 from its lagna. */
    public Rashi rashiOf(int house) {
        return Rashi.values()[(lagna.ordinal() + house - 1) % 12];
    }

    public int houseOf(Graha g) {
        return lagna.countTo(signs.get(g));
    }
}
