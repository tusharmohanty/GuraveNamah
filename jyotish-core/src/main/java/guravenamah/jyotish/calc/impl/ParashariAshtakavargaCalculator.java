package guravenamah.jyotish.calc.impl;

import guravenamah.jyotish.calc.AshtakavargaCalculator;
import guravenamah.jyotish.model.Ashtakavarga;
import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.Rashi;
import guravenamah.jyotish.rules.AshtakavargaRules;

import java.util.EnumMap;
import java.util.Map;

/** BPHS ch. 66-69 as in the rulebook. Only the seven grahas count as contributors and as occupants. */
public final class ParashariAshtakavargaCalculator implements AshtakavargaCalculator {
    /** Sign pairs with one lord, ch. 68 (Cancer and Leo have one sign each and are never reduced). */
    static final Rashi[][] PAIRS = {
            {Rashi.ARIES, Rashi.SCORPIO}, {Rashi.TAURUS, Rashi.LIBRA}, {Rashi.GEMINI, Rashi.VIRGO},
            {Rashi.SAGITTARIUS, Rashi.PISCES}, {Rashi.CAPRICORN, Rashi.AQUARIUS}};

    @Override
    public Ashtakavarga ashtakavarga(Chart chart) {
        int[] contributorSign = new int[8];
        for (int i = 0; i < 7; i++) contributorSign[i] = chart.position(Graha.SEVEN[i]).rashi().ordinal();
        contributorSign[AshtakavargaRules.LAGNA] = chart.lagnaRashi().ordinal();
        boolean[] occupied = new boolean[12];
        for (Graha g : Graha.SEVEN) occupied[chart.position(g).rashi().ordinal()] = true;

        Map<Graha, int[]> bav = new EnumMap<>(Graha.class), tri = new EnumMap<>(Graha.class),
                red = new EnumMap<>(Graha.class);
        Map<Graha, Integer> rp = new EnumMap<>(Graha.class), gp = new EnumMap<>(Graha.class);
        int[] sav = new int[12];
        for (Graha p : Graha.SEVEN) {
            int[] b = bav(p, contributorSign);
            for (int s = 0; s < 12; s++) sav[s] += b[s];
            int[] t = trikonaShodhana(b);
            int[] e = ekadhipatyaShodhana(t, occupied);
            bav.put(p, b);
            tri.put(p, t);
            red.put(p, e);
            int rasi = 0;
            for (Rashi r : Rashi.values()) rasi += e[r.ordinal()] * AshtakavargaRules.rasiMultiplier(r);
            int graha = 0;
            for (Graha o : Graha.SEVEN) {
                graha += e[chart.position(o).rashi().ordinal()] * AshtakavargaRules.grahaMultiplier(o);
            }
            rp.put(p, rasi);
            gp.put(p, graha);
        }
        return new Ashtakavarga(bav, sav, tri, red, rp, gp);
    }

    static int[] bav(Graha p, int[] contributorSign) {
        int[] b = new int[12];
        for (int c = 0; c < 8; c++) {
            for (int house : AshtakavargaRules.bindus(p, c)) b[(contributorSign[c] + house - 1) % 12]++;
        }
        return b;
    }

    /** Ch. 67: in each trine subtract the smallest from all three; a trine holding a 0 is left alone. */
    static int[] trikonaShodhana(int[] in) {
        int[] out = in.clone();
        for (int start = 0; start < 4; start++) {
            int a = in[start], b = in[start + 4], c = in[start + 8];
            int min = Math.min(a, Math.min(b, c));
            if (min == 0) continue;
            out[start] = a - min;
            out[start + 4] = b - min;
            out[start + 8] = c - min;   // all equal -> all 0
        }
        return out;
    }

    /** Ch. 68, after trikona shodhana. "Occupied" = one of the seven grahas is in the sign. */
    static int[] ekadhipatyaShodhana(int[] in, boolean[] occupied) {
        int[] out = in.clone();
        for (Rashi[] pair : PAIRS) {
            int i = pair[0].ordinal(), j = pair[1].ordinal();
            int a = in[i], b = in[j];
            if (a == 0 || b == 0) continue;
            boolean oa = occupied[i], ob = occupied[j];
            if (oa && ob) continue;
            if (oa || ob) {
                int occ = oa ? i : j, emp = oa ? j : i;
                out[emp] = in[emp] > in[occ] ? in[emp] - in[occ] : 0;
            } else if (a == b) {
                out[i] = 0;
                out[j] = 0;
            } else {
                // [VARIANT] Both translations: both take the smaller. Santhanam's worked examples disagree.
                int m = Math.min(a, b);
                out[i] = m;
                out[j] = m;
            }
        }
        return out;
    }
}
