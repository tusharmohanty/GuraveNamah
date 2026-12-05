package guravenamah.jyotish.scoring;

import guravenamah.jyotish.Parashari;
import guravenamah.jyotish.calc.impl.ParashariShadbalaCalculator;
import guravenamah.jyotish.calc.impl.ParashariVargaCalculator;
import guravenamah.jyotish.model.Afflictions;
import guravenamah.jyotish.model.Ashtakavarga;
import guravenamah.jyotish.model.Aspect;
import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Dignity;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.Lordship;
import guravenamah.jyotish.model.NeechaBhanga;
import guravenamah.jyotish.model.Rashi;
import guravenamah.jyotish.model.Shadbala;
import guravenamah.jyotish.model.Varga;
import guravenamah.jyotish.model.Yogas;
import guravenamah.jyotish.rules.DignityRules;
import guravenamah.jyotish.rules.FunctionalNatureRules;
import guravenamah.jyotish.rules.ShadbalaRules;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * The Planet Strength Model ("Planet Strength Model: Placement Context and Scoring", v2) as code.
 * Every weight and reference marked [Invented] in the doc is a guess until calibrated on real charts.
 */
public final class FiveLayerScorer implements ChartScorer {
    /** The nine vargas outside the saptavarga, with their shodasavarga vimshopaka weights (sum 9.5). */
    static final Map<Varga, Double> EXTRA_VARGAS = new EnumMap<>(Map.of(
            Varga.D4, 0.5, Varga.D10, 0.5, Varga.D16, 2.0, Varga.D20, 0.5, Varga.D24, 0.5, Varga.D27, 0.5,
            Varga.D40, 0.5, Varga.D45, 0.5, Varga.D60, 4.0));
    /** House karakas, BPHS 32.34 (rulebook houses table), index = house - 1. */
    static final Graha[] HOUSE_KARAKA = {Graha.SUN, Graha.JUPITER, Graha.MARS, Graha.MOON, Graha.JUPITER, Graha.MARS,
            Graha.VENUS, Graha.SATURN, Graha.JUPITER, Graha.MERCURY, Graha.JUPITER, Graha.SATURN};

    /**
     * Vargottama lifts positional strength by this much, capped at 1 [Invented]. The D9 relationship is already in
     * saptavargaja points, but vargottama is read as strength whatever the sign, so a small extra is given.
     */
    static final double VARGOTTAMA_BONUS = 0.1;

    private final Parashari p;

    public FiveLayerScorer(Parashari p) {
        this.p = p;
    }

    @Override
    public ChartScore score(Chart chart) {
        Map<Graha, Shadbala> sb = p.shadbala().shadbala(chart);
        Ashtakavarga av = p.ashtakavarga().ashtakavarga(chart);
        Yogas yogas = p.yogas().yogas(chart);

        // Layers 1-2 for the seven, then the nodes from their dispositors.
        Map<Graha, double[]> nnPs = new EnumMap<>(Graha.class);
        for (Graha g : Graha.SEVEN) nnPs.put(g, new double[]{inner(chart, g, sb.get(g)),
                Math.min(1, positional(chart, g, sb.get(g), av) + (yogas.isVargottama(g) ? VARGOTTAMA_BONUS : 0))});
        for (Graha g : new Graha[]{Graha.RAHU, Graha.KETU}) nnPs.put(g, nnPs.get(chart.position(g).rashi().lord()));
        Map<Graha, Double> k = new EnumMap<>(Graha.class);
        nnPs.forEach((g, v) -> k.put(g, 0.5 * v[0] + 0.5 * v[1]));

        Map<Graha, Double> f = new EnumMap<>(Graha.class);
        for (Graha g : Graha.values()) f.put(g, functional(chart, g));

        Map<Graha, PlanetScore> planets = new EnumMap<>(Graha.class);
        for (Graha g : Graha.values()) planets.put(g, planet(chart, g, nnPs.get(g), k, f, sb, yogas));

        List<HouseScore> houses = new ArrayList<>();
        for (int h = 1; h <= 12; h++) houses.add(house(chart, h, planets, av));
        return new ChartScore(planets, List.copyOf(houses), yogas);
    }

    // ---- Layer 1 ----

    double inner(Chart chart, Graha g, Shadbala s) {
        double uccha = s.sthana().uccha();
        NeechaBhanga nb = p.neechaBhanga().neechaBhanga(chart, g);
        if (nb.debilitated() && nb.cancelled()) uccha = 60 - uccha;   // [Invented] mirror
        double d1 = ParashariShadbalaCalculator.vargaPoints(p.relationships(), chart, g, Varga.D1);
        double kala = s.kala().total() - s.kala().yuddha();          // yuddha belongs to layer 3
        double sum = uccha + d1 + s.chesta() + s.naisargika() + kala;
        double[] min = ShadbalaRules.componentMinimums(g);
        double ref = min[2] + min[3] + 30 + 22.5 + s.naisargika();   // [Invented] reference
        return Math.min(sum / ref, 1.5) / 1.5;
    }

    // ---- Layer 2 ----

    double positional(Chart chart, Graha g, Shadbala s, Ashtakavarga av) {
        double d1 = ParashariShadbalaCalculator.vargaPoints(p.relationships(), chart, g, Varga.D1);
        double sum = s.dig() + s.sthana().kendradi() + s.sthana().ojayugma() + s.sthana().drekkana()
                + (s.sthana().saptavargaja() - d1);
        double[] min = ShadbalaRules.componentMinimums(g);
        double psb = Math.min(sum / (min[1] + 0.6 * min[0]), 1.5) / 1.5;   // [Invented] reference
        double v = 0;
        for (var e : EXTRA_VARGAS.entrySet()) v += e.getValue() * vishwa(chart, g, e.getKey()) / 20.0;
        double a = av.bav(g, chart.position(g).rashi());
        return 0.6 * psb + 0.25 * v / 9.5 + 0.15 * a / 8.0;
    }

    /** Varga vishwa out of 20 (BPHS 7.25): own 20, great friend 18, friend 15, neutral 10, enemy 7, great enemy 5. */
    double vishwa(Chart chart, Graha g, Varga v) {
        Rashi s = ParashariVargaCalculator.sign(chart.position(g).longitude(), v);
        if (s.lord() == g || s == DignityRules.exaltation(g, p.conventions()).sign()) return 20;  // exalted as own [VARIANT]
        return switch (p.relationships().compound(chart, g, s.lord())) {
            case GREAT_FRIEND -> 18; case FRIEND -> 15; case NEUTRAL -> 10; case ENEMY -> 7; case GREAT_ENEMY -> 5;
        };
    }

    // ---- Layers 3-4 ----

    private PlanetScore planet(Chart chart, Graha g, double[] nnPs, Map<Graha, Double> k, Map<Graha, Double> f,
                               Map<Graha, Shadbala> sb, Yogas yogas) {
        Afflictions af = p.afflictions().afflictions(chart, g);
        Rashi sign = chart.position(g).rashi();
        Graha starLord = chart.position(g).longitude().nakshatra().lord();

        double c = af.combustion().combust() ? 0.5 + 0.5 * af.combustion().distance() / af.combustion().orb() : 1;
        double d = sign.lord() == g ? 0 : 2 * k.get(sign.lord()) - 1;
        double rel = starLord == g ? 2 : switch (p.relationships().compound(chart, g, starLord)) {
            case GREAT_FRIEND -> 2; case FRIEND -> 1; case NEUTRAL -> 0; case ENEMY -> -1; case GREAT_ENEMY -> -2;
        };
        double n = 0.5 * rel / 2 + 0.5 * (2 * k.get(starLord) - 1);
        double gTerm = 0;
        if (sb.containsKey(g)) gTerm = clip((sb.get(g).drik() + sb.get(g).kala().yuddha()) / 30);
        double mks = 0;
        if (af.mks().inMks()) {
            Dignity dg = p.dignity().dignity(chart, g);
            boolean strong = dg == Dignity.OWN_SIGN || dg == Dignity.MOOLATRIKONA || dg == Dignity.EXALTED;
            mks = strong ? -0.5 : -1;
        }
        double gr = af.grahana().present() ? -Math.max(0, 1 - af.grahana().distance() / 30) : 0;
        double sc = clip(0.3 * d + 0.25 * n + 0.25 * gTerm + 0.2 * (mks + gr));
        double kk = k.get(g);
        double e = kk * c * (1 + 0.25 * sc);

        Afflictions.Kartari kar = af.kartari();
        double kt;
        if (kar.papa() && !kar.shubha()) kt = -1;
        else if (kar.shubha() && !kar.papa()) kt = 1;
        else if (!kar.papa() && !kar.shubha() && kar.papaSides() == 1 && kar.shubhaSides() == 0) kt = -0.5;  // partial
        else kt = 0;
        double phi = 0;
        for (Graha o : chart.bhava(chart.houseOf(g)).occupants()) if (o != g) phi += influence(chart, o, f);
        for (Aspect a : p.aspects().aspectsOnGraha(chart, g)) phi += influence(chart, a.from(), f) * a.strength();
        phi = clip(phi);
        double i = clip(0.5 * kt + 0.5 * phi);

        double fg = f.get(g);
        double h = occupied(chart.houseOf(g), fg);
        double fNl = f.get(starLord);
        double o = 0.6 * fg + 0.2 * h + 0.2 * fNl;
        double r = e * clip(o + 0.25 * i);
        var yoga = yogas.formed().stream().filter(y -> y.graha() == g).findFirst().map(Yogas.Mahapurusha::name).orElse(null);
        return new PlanetScore(g, nnPs[0], nnPs[1], kk, c, d, n, gTerm, mks, gr, sc, e, kt, phi, i, fg, h, fNl,
                o, r, yogas.isVargottama(g), yoga);
    }

    /** h: +1 kendra or trikona, -1 in 6/8/12 (+1 there for a negative-f planet, viparita reading), else 0. */
    static double occupied(int house, double f) {
        return switch (house) {
            case 1, 4, 5, 7, 9, 10 -> 1;
            case 6, 8, 12 -> f < 0 ? 1 : -1;
            default -> 0;
        };
    }

    /** f: the BPHS ch. 34 per-lagna verdict where stated, else the general rules (model doc layer 4). */
    public double functional(Chart chart, Graha g) {
        if (g.isNode()) return 0;
        Lordship l = p.lordship().lordship(chart, g);
        var stated = FunctionalNatureRules.stated(chart.lagnaRashi(), g);
        if (stated != null) {
            return switch (stated) {
                case BENEFIC -> l.has(Lordship.Role.YOGAKARAKA) ? 1 : 0.75;
                case MALEFIC -> -0.75;
                case NEUTRAL, MIXED -> 0;
            };
        }
        if (l.has(Lordship.Role.YOGAKARAKA)) return 1;
        List<Integer> houses = l.houses();
        List<Double> scores = new ArrayList<>();
        boolean trikona = false;
        for (int hse : houses) {
            if (hse == 1 || hse == 5 || hse == 9) trikona = true;
            Double s = houseScore(chart, g, hse, houses);
            if (s != null) scores.add(s);
        }
        if (trikona) return 0.75;
        if (scores.isEmpty()) return 0;
        return scores.stream().mapToDouble(Double::doubleValue).average().orElse(0);
    }

    private Double houseScore(Chart chart, Graha g, int hse, List<Integer> all) {
        return switch (hse) {
            case 1, 5, 9 -> 0.75;
            case 4, 7, 10 -> p.nature().isBenefic(chart, g) ? -0.25 * planetGrade(g) * houseGrade(hse) : 0.0;
            case 3, 6, 11 -> -0.75;
            case 8 -> (g == Graha.SUN || g == Graha.MOON) ? 0.0
                    : (all.contains(3) || all.contains(7) || all.contains(11)) ? -1.0 : -0.75;
            default -> null;   // 2nd, 12th: by the other house (34.5)
        };
    }

    static double planetGrade(Graha g) {
        return switch (g) {
            case MOON -> 0.4; case MERCURY -> 0.6; case JUPITER -> 0.8; case VENUS -> 1.0; default -> 0;
        };
    }

    static double houseGrade(int h) {
        return switch (h) {
            case 4 -> 0.8; case 7 -> 0.9; case 10 -> 1.0; default -> 0;
        };
    }

    // ---- Layer 5 ----

    private HouseScore house(Chart chart, int hse, Map<Graha, PlanetScore> ps, Ashtakavarga av) {
        Graha lord = chart.bhava(hse).lord();
        int from = Math.floorMod(chart.houseOf(lord) - hse, 12) + 1;
        double place = switch (from) {
            case 1, 4, 5, 7, 9, 10 -> 1;
            case 6, 8, 12 -> -1;
            default -> 0;
        };
        double l = ps.get(lord).r() + 0.25 * place;
        // Average, not sum (Tushar, 2026-12-04): a sum of several E values pinned q at -1.
        double q = 0;
        int count = 0;
        for (Graha o : chart.bhava(hse).occupants()) {
            if (o == lord) continue;   // counted in l only
            q += sign(chart, o) * ps.get(o).e();
            count++;
        }
        for (Aspect a : p.aspects().aspectsOnHouse(chart, hse)) {
            if (!a.isFull()) continue;   // full aspects only (Tushar, 2026-12-04): partial ones saturated q
            q += sign(chart, a.from()) * ps.get(a.from()).e() * a.strength();
            count++;
        }
        q = count == 0 ? 0 : clip(q / count);
        double v = clip((av.sav(chart.bhava(hse).rashi()) - 28) / 12.0);
        Afflictions.Kartari kar = p.afflictions().kartariOnHouse(chart, hse);
        double t = kar.shubha() && !kar.papa() ? 1 : kar.papa() && !kar.shubha() ? -1 : 0;
        double c = clip(2 * ps.get(HOUSE_KARAKA[hse - 1]).e() - 1);   // E can reach 1.25
        double hs = 0.35 * l + 0.25 * q + 0.2 * v + 0.1 * t + 0.1 * c;
        return new HouseScore(hse, lord, l, q, v, t, c, hs, ps.get(lord).e());
    }

    /**
     * Direction of a joining or aspecting planet: the mean of its natural (+1 / -1, yogakaraka +1) and functional
     * nature (Tushar, 2026-12-04). A functional-malefic Jupiter's aspect is mildly positive (+0.125) instead of -0.75.
     */
    double influence(Chart chart, Graha o, Map<Graha, Double> f) {
        return 0.5 * sign(chart, o) + 0.5 * f.get(o);
    }

    /** +1 natural benefic or yogakaraka (always a benefic, Tushar 2026-12-04), -1 otherwise. */
    public double sign(Chart chart, Graha o) {
        boolean yk = !o.isNode() && p.lordship().lordship(chart, o).has(Lordship.Role.YOGAKARAKA);
        return yk || p.nature().isBenefic(chart, o) ? 1 : -1;
    }

    static double clip(double x) {
        return Math.max(-1, Math.min(1, x));
    }
}
