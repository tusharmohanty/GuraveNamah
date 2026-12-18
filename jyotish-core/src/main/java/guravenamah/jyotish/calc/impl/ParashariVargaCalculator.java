package guravenamah.jyotish.calc.impl;

import guravenamah.jyotish.calc.VargaCalculator;
import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.Longitude;
import guravenamah.jyotish.model.Rashi;
import guravenamah.jyotish.model.Varga;
import guravenamah.jyotish.model.VargaChart;

import java.util.EnumMap;
import java.util.Map;

/**
 * All sixteen vargas of BPHS ch. 6, following the rulebook's start-rule table (verified against
 * Santhanam ch. 6-7 and the second translation). Part p (1-based) = floor(d / (30/n)) + 1, then
 * count forward from the start sign.
 */
public final class ParashariVargaCalculator implements VargaCalculator {

    @Override
    public boolean supports(Varga v) {
        return true;
    }

    @Override
    public VargaChart varga(Chart chart, Varga v) {
        Map<Graha, Rashi> signs = new EnumMap<>(Graha.class);
        for (Graha g : Graha.values()) signs.put(g, sign(chart.position(g).longitude(), v));
        return new VargaChart(v, sign(chart.lagna(), v), signs);
    }

    /** Varga sign of a longitude. */
    public static Rashi sign(Longitude lon, Varga v) {
        Rashi s = lon.rashi();
        double d = lon.degreeInSign();
        if (v == Varga.D30) return trimsamsa(s, d);
        int p = Math.min(v.division - 1, (int) Math.floor(d / (30.0 / v.division)));   // 0-based part
        boolean odd = s.isOdd();
        Rashi.Modality m = s.modality();
        Rashi start = switch (v) {
            case D1 -> s;
            case D2 -> (odd == (p == 0)) ? Rashi.LEO : Rashi.CANCER;   // odd: Sun then Moon; even: Moon then Sun
            case D3 -> s.plus(1 + 4 * p);                               // 1st, 5th, 9th from S
            case D4 -> s.plus(1 + 3 * p);                               // 1st, 4th, 7th, 10th from S
            case D7 -> odd ? s : s.plus(7);
            case D9 -> switch (m) { case MOVABLE -> s; case FIXED -> s.plus(9); case DUAL -> s.plus(5); };
            case D10 -> odd ? s : s.plus(9);
            case D12, D60 -> s;
            case D16, D45 -> switch (m) { case MOVABLE -> Rashi.ARIES; case FIXED -> Rashi.LEO; case DUAL -> Rashi.SAGITTARIUS; };
            case D20 -> switch (m) { case MOVABLE -> Rashi.ARIES; case FIXED -> Rashi.SAGITTARIUS; case DUAL -> Rashi.LEO; };
            case D24 -> odd ? Rashi.LEO : Rashi.CANCER;
            case D27 -> switch (s.element()) {
                case AGNI -> Rashi.ARIES; case PRITHVI -> Rashi.CANCER; case VAYU -> Rashi.LIBRA; case JALA -> Rashi.CAPRICORN;
                case AKASHA -> throw new IllegalStateException("no sign is of ether");
            };
            case D40 -> odd ? Rashi.ARIES : Rashi.LIBRA;
            case D30 -> throw new IllegalStateException();
        };
        // D2, D3 and D4 already point at the part's sign; the rest count p signs on from the start.
        return switch (v) {
            case D2, D3, D4 -> start;
            default -> start.plus(p + 1);
        };
    }

    /** D30, unequal parts (ch. 6 vv. 27-28). */
    static Rashi trimsamsa(Rashi s, double d) {
        if (s.isOdd()) {
            if (d < 5) return Rashi.ARIES;        // Mars
            if (d < 10) return Rashi.AQUARIUS;    // Saturn
            if (d < 18) return Rashi.SAGITTARIUS; // Jupiter
            if (d < 25) return Rashi.GEMINI;      // Mercury
            return Rashi.LIBRA;                   // Venus
        }
        if (d < 5) return Rashi.TAURUS;           // Venus
        if (d < 12) return Rashi.VIRGO;           // Mercury
        if (d < 20) return Rashi.PISCES;          // Jupiter
        if (d < 25) return Rashi.CAPRICORN;       // Saturn
        return Rashi.SCORPIO;                     // Mars
    }
}
