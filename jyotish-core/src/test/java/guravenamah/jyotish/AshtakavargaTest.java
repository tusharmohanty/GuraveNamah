package guravenamah.jyotish;

import guravenamah.jyotish.model.Ashtakavarga;
import guravenamah.jyotish.model.BirthData;
import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.Rashi;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Map;

import static guravenamah.jyotish.calc.impl.ParashariAshtakavargaCalculatorAccess.*;
import static guravenamah.jyotish.model.Graha.*;
import static org.junit.jupiter.api.Assertions.*;

class AshtakavargaTest {
    private final Parashari p = Parashari.standard();

    @Test
    void totalsAreFixedForEveryChart() {
        // The row totals of the ch. 66 table do not depend on the chart.
        Map<Graha, Integer> expected = Map.of(SUN, 48, MOON, 49, MARS, 39, MERCURY, 54, JUPITER, 56, VENUS, 52,
                SATURN, 39);
        Chart[] charts = {
                Charts.lagna(Rashi.ARIES, 1).put(SUN, Rashi.LEO, 3).put(MOON, Rashi.TAURUS, 9).put(MARS, Rashi.CAPRICORN, 1)
                        .put(MERCURY, Rashi.VIRGO, 5).put(JUPITER, Rashi.CANCER, 20).put(VENUS, Rashi.LIBRA, 2)
                        .put(SATURN, Rashi.AQUARIUS, 7).chart(),
                Charts.lagna(Rashi.SCORPIO, 1).chart()   // everything in one sign
        };
        for (Chart c : charts) {
            Ashtakavarga a = p.ashtakavarga().ashtakavarga(c);
            expected.forEach((g, t) -> assertEquals(t, Arrays.stream(a.bav().get(g)).sum(), g + " BAV"));
            assertEquals(337, Arrays.stream(a.sav()).sum());
            for (Graha g : Graha.SEVEN) for (int v : a.bav().get(g)) assertTrue(v >= 0 && v <= 8);
        }
    }

    @Test
    void allInOneSignGivesTheTableDirectly() {
        // Everything (lagna included) in Aries: the Sun's BAV in sign n is the count of contributors whose row has n.
        Chart all = Charts.lagna(Rashi.ARIES, 1)
                .put(SUN, Rashi.ARIES, 1).put(MOON, Rashi.ARIES, 2).put(MARS, Rashi.ARIES, 3).put(MERCURY, Rashi.ARIES, 4)
                .put(JUPITER, Rashi.ARIES, 5).put(VENUS, Rashi.ARIES, 6).put(SATURN, Rashi.ARIES, 7).chart();
        int[] sun = p.ashtakavarga().ashtakavarga(all).bav().get(SUN);
        // House 11 is in every row but Venus's: 7. House 1: Sun, Mars, Saturn = 3. House 12: Mercury, Venus, Lagna = 3.
        assertEquals(7, sun[Rashi.AQUARIUS.ordinal()]);
        assertEquals(3, sun[Rashi.ARIES.ordinal()]);
        assertEquals(3, sun[Rashi.PISCES.ordinal()]);
        // House 7: Sun, Mars, Venus, Saturn = 4.
        assertEquals(4, sun[Rashi.LIBRA.ordinal()]);
    }

    @Test
    void trikonaShodhana() {
        int[] in = new int[12];
        // Fire trine Aries 5, Leo 3, Sagittarius 4 -> 2, 0, 1.
        in[0] = 5; in[4] = 3; in[8] = 4;
        // Earth trine with a zero: unchanged. Taurus 0, Virgo 2, Capricorn 6.
        in[1] = 0; in[5] = 2; in[9] = 6;
        // Air trine all equal: all 0.
        in[2] = 3; in[6] = 3; in[10] = 3;
        // Water trine Cancer 1, Scorpio 4, Pisces 7 -> 0, 3, 6.
        in[3] = 1; in[7] = 4; in[11] = 7;
        assertArrayEquals(new int[]{2, 0, 0, 0, 0, 2, 0, 3, 1, 6, 0, 6}, trikona(in));
    }

    @Test
    void ekadhipatyaShodhana() {
        boolean[] occ = new boolean[12];
        int[] in = new int[12];
        // Mars pair: Aries 1 occupied, Scorpio 3 empty -> Scorpio 2 (rulebook example).
        in[0] = 1; in[7] = 3; occ[0] = true;
        // Venus pair: Taurus 4 occupied, Libra 2 empty -> Libra 0.
        in[1] = 4; in[6] = 2; occ[1] = true;
        // Mercury pair: both empty, unequal 2 and 1 -> 1 and 1.
        in[2] = 2; in[5] = 1;
        // Jupiter pair: both empty and equal -> 0 and 0.
        in[8] = 3; in[11] = 3;
        // Saturn pair: both occupied -> unchanged.
        in[9] = 5; in[10] = 2; occ[9] = true; occ[10] = true;
        // Cancer and Leo never change.
        in[3] = 6; in[4] = 7;
        assertArrayEquals(new int[]{1, 4, 1, 6, 7, 1, 0, 2, 0, 5, 2, 0}, ekadhipatya(in, occ));
        // A zero in the pair leaves it alone.
        int[] z = new int[12];
        z[0] = 0; z[7] = 4;
        assertArrayEquals(z, ekadhipatya(z, new boolean[12]));
    }

    @Test
    void pindaOnARealChart() {
        Charts.loadNative();
        Chart c = p.charts().build(new BirthData("Pindayu example", LocalDate.of(1944, 5, 21), LocalTime.of(19, 1, 15),
                "Asia/Kolkata", 13 + 40 / 60.0, 79 + 20 / 60.0, "13N40 79E20"));
        Ashtakavarga a = p.ashtakavarga().ashtakavarga(c);
        assertEquals(337, Arrays.stream(a.sav()).sum());
        for (Graha g : Graha.SEVEN) {
            int[] r = a.reduced().get(g), b = a.bav().get(g);
            for (int s = 0; s < 12; s++) assertTrue(r[s] <= b[s] && r[s] >= 0);
            int rasi = 0;
            for (Rashi s : Rashi.values()) rasi += r[s.ordinal()] * guravenamah.jyotish.rules.AshtakavargaRules.rasiMultiplier(s);
            assertEquals(rasi, a.rasiPinda().get(g));
            assertEquals(a.rasiPinda().get(g) + a.grahaPinda().get(g), a.shodhyaPinda(g));
        }
    }
}
