package guravenamah.jyotish.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * The D1 (rashi) chart: lagna, the nine grahas, and the twelve whole-sign houses.
 * Immutable. Build it with a {@code ChartBuilder}, or directly from known longitudes (tests, book charts).
 */
public final class Chart {
    private final BirthData birthData;
    private final double ayanamsa;
    private final Longitude lagna;
    private final Map<Graha, GrahaPosition> positions;
    private final List<Bhava> bhavas;

    public Chart(BirthData birthData, double ayanamsa, Longitude lagna, Map<Graha, GrahaPosition> positions) {
        if (positions.size() != Graha.values().length) {
            throw new IllegalArgumentException("all nine grahas are required, got " + positions.keySet());
        }
        this.birthData = birthData;
        this.ayanamsa = ayanamsa;
        this.lagna = lagna;
        this.positions = Collections.unmodifiableMap(new EnumMap<>(positions));
        List<Bhava> bs = new ArrayList<>(12);
        for (int h = 1; h <= 12; h++) {
            Rashi r = lagna.rashi().plus(h);
            List<Graha> occ = new ArrayList<>();
            for (GrahaPosition p : this.positions.values()) if (p.rashi() == r) occ.add(p.graha());
            bs.add(new Bhava(h, r, occ));
        }
        this.bhavas = List.copyOf(bs);
    }

    public BirthData birthData() {
        return birthData;
    }

    public double ayanamsa() {
        return ayanamsa;
    }

    public Longitude lagna() {
        return lagna;
    }

    public Rashi lagnaRashi() {
        return lagna.rashi();
    }

    public GrahaPosition position(Graha g) {
        return positions.get(g);
    }

    public Map<Graha, GrahaPosition> positions() {
        return positions;
    }

    /** Houses 1..12; index 0 is the 1st house. */
    public List<Bhava> bhavas() {
        return bhavas;
    }

    public Bhava bhava(int number) {
        return bhavas.get(number - 1);
    }

    /** House (1..12) a graha occupies, counted from the lagna. */
    public int houseOf(Graha g) {
        return lagna.rashi().countTo(positions.get(g).rashi());
    }

    /** House (1..12) a sign falls in. */
    public int houseOf(Rashi r) {
        return lagna.rashi().countTo(r);
    }

    /** Houses (1..12) owned by a graha; empty for Rahu and Ketu. */
    public List<Integer> housesOwnedBy(Graha g) {
        List<Integer> out = new ArrayList<>(2);
        for (Bhava b : bhavas) if (b.lord() == g) out.add(b.number());
        return out;
    }
}
