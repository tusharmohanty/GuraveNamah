package guravenamah.jyotish.rules;

import guravenamah.jyotish.model.Graha;

import java.util.List;

import static guravenamah.jyotish.model.Graha.*;

/** The fixed karaka of each house, BPHS 32.34 (rulebook houses table). */
public final class KarakaRules {
    private static final List<Graha> HOUSES = List.of(SUN, JUPITER, MARS, MOON, JUPITER, MARS, VENUS, SATURN, JUPITER,
            MERCURY, JUPITER, SATURN);

    private KarakaRules() {
    }

    /** {@code house} is 1 to 12. */
    public static Graha ofHouse(int house) {
        return HOUSES.get(house - 1);
    }
}
