package guravenamah.jyotish.calc.impl;

import guravenamah.jyotish.calc.CharaKarakaCalculator;
import guravenamah.jyotish.model.CharaKarakas;
import guravenamah.jyotish.model.CharaKarakas.Role;
import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.Varga;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * The project's blended scheme (Tushar, 2026-12-04): BPHS ch. 32 eight karakas with Rahu, BPHS/Jaimini tie merge,
 * fixed-karaka fallback. Without a tie it gives exactly the BPHS 8 list.
 */
public final class BlendedCharaKarakaCalculator implements CharaKarakaCalculator {
    static final List<Graha> CANDIDATES = List.of(Graha.SUN, Graha.MOON, Graha.MARS, Graha.MERCURY, Graha.JUPITER,
            Graha.VENUS, Graha.SATURN, Graha.RAHU);
    static final List<Role> EIGHT = List.of(Role.values());
    /** After a tie: Matru and Putra are one role, so seven slots. */
    static final List<Role> SEVEN = List.of(Role.ATMA, Role.AMATYA, Role.BHRATRU, Role.MATRU, Role.PITRU, Role.GNATI,
            Role.DARA);

    @Override
    public CharaKarakas charaKarakas(Chart chart) {
        Map<Graha, Double> eff = new EnumMap<>(Graha.class);
        for (Graha g : CANDIDATES) {
            double d = chart.position(g).longitude().degreeInSign();
            eff.put(g, g == Graha.RAHU ? 30 - d : d);
        }
        List<Graha> ranking = new ArrayList<>(CANDIDATES);
        ranking.sort(Comparator.comparingDouble((Graha g) -> -eff.get(g)));

        // Group exact ties, to the second of arc (32.3-8: degrees, then minutes, then seconds).
        List<List<Graha>> groups = new ArrayList<>();
        long last = Long.MIN_VALUE;
        for (Graha g : ranking) {
            long sec = Math.round(eff.get(g) * 3600);
            if (sec == last) groups.get(groups.size() - 1).add(g);
            else groups.add(new ArrayList<>(List.of(g)));
            last = sec;
        }
        boolean tie = groups.size() < ranking.size();
        List<Role> slots = tie ? SEVEN : EIGHT;

        Map<Role, List<Graha>> karakas = new EnumMap<>(Role.class);
        for (Role r : Role.values()) karakas.put(r, List.of());
        for (int i = 0; i < slots.size() && i < groups.size(); i++) {
            karakas.put(slots.get(i), List.copyOf(groups.get(i)));
            if (tie && slots.get(i) == Role.MATRU) karakas.put(Role.PUTRA, List.copyOf(groups.get(i)));
        }
        Map<Role, List<Graha>> fallback = new EnumMap<>(Role.class);
        karakas.forEach((r, g) -> {
            if (g.isEmpty()) fallback.put(r, fixedKarakas(r));
        });
        var karakamsa = ParashariVargaCalculator.sign(chart.position(karakas.get(Role.ATMA).get(0)).longitude(),
                Varga.D9);
        return new CharaKarakas(List.copyOf(ranking), eff, karakas, tie, fallback, karakamsa);
    }

    /** Fixed (sthira) karakas, BPHS 32.18-21 as in the rulebook. "Stronger of two" is left to the reader. */
    static List<Graha> fixedKarakas(Role r) {
        return switch (r) {
            case PITRU -> List.of(Graha.SUN, Graha.VENUS);
            case MATRU -> List.of(Graha.MOON, Graha.MARS);
            case BHRATRU -> List.of(Graha.MARS);
            case GNATI -> List.of(Graha.MERCURY);
            case PUTRA -> List.of(Graha.SATURN);
            case DARA -> List.of(Graha.VENUS);
            case ATMA, AMATYA -> List.of();
        };
    }
}
