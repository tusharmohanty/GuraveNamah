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
    private final double julianDayUt;
    private final Longitude mc;

    /** Chart from known longitudes only (book charts, tests): no time or MC, so time-based strengths are unavailable. */
    public Chart(BirthData birthData, double ayanamsa, Longitude lagna, Map<Graha, GrahaPosition> positions) {
        this(birthData, ayanamsa, lagna, positions, Double.NaN, null);
    }

    /**
     * @param julianDayUt moment of the chart (UT), needed for kala bala and other time-based rules
     * @param mc          sidereal midheaven (10th cusp), needed for dig bala
     */
    public Chart(BirthData birthData, double ayanamsa, Longitude lagna, Map<Graha, GrahaPosition> positions,
                 double julianDayUt, Longitude mc) {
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
        this.julianDayUt = julianDayUt;
        this.mc = mc;
    }

    /** NaN when the chart was built from longitudes alone. */
    public double julianDayUt() {
        return julianDayUt;
    }

    /** Sidereal midheaven, or null when unknown. */
    public Longitude mc() {
        return mc;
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

    /** The janma nakshatra: the Moon's. */
    public Nakshatra janmaNakshatra() {
        return positions.get(Graha.MOON).longitude().nakshatra();
    }

    /** The taras counted from the Moon's nakshatra. */
    public Navatara janmaNavatara() {
        return new Navatara(janmaNakshatra());
    }

    /** The taras counted from the lagna's nakshatra. */
    public Navatara lagnaNavatara() {
        return new Navatara(lagna.nakshatra());
    }

    /** The special nakshatras counted from the Moon's nakshatra. */
    public SpecialNakshatras janmaSpecialNakshatras() {
        return new SpecialNakshatras(janmaNakshatra());
    }

    /** The special nakshatras counted from the lagna's nakshatra. */
    public SpecialNakshatras lagnaSpecialNakshatras() {
        return new SpecialNakshatras(lagna.nakshatra());
    }

    /** The grahas in a star. One in Abhijit's arc is in the nakshatra under it too. */
    public List<Graha> occupants(Star star) {
        return positions.values().stream().filter(p -> star.holds(p.longitude())).map(GrahaPosition::graha).toList();
    }

    /** House (1..12) a graha occupies, counted from the lagna. */
    public int houseOf(Graha g) {
        return lagna.rashi().countTo(positions.get(g).rashi());
    }

    /** House (1..12) a sign falls in. */
    public int houseOf(Rashi r) {
        return lagna.rashi().countTo(r);
    }

    /**
     * Houses (1..12) owned by a graha, as primary lord or co-lord: the Moon owns the house of Taurus, Rahu that of
     * Aquarius and Ketu that of Scorpio (confirmed/lordship.md).
     */
    public List<Integer> housesOwnedBy(Graha g) {
        List<Integer> out = new ArrayList<>(2);
        for (Bhava b : bhavas) if (b.rashi().lords().contains(g)) out.add(b.number());
        return out;
    }
}
