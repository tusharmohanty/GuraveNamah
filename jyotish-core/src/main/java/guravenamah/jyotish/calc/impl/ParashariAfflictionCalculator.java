package guravenamah.jyotish.calc.impl;

import guravenamah.jyotish.calc.AfflictionCalculator;
import guravenamah.jyotish.calc.AspectCalculator;
import guravenamah.jyotish.calc.DignityCalculator;
import guravenamah.jyotish.calc.LordshipCalculator;
import guravenamah.jyotish.calc.NaturalNatureCalculator;
import guravenamah.jyotish.model.Afflictions;
import guravenamah.jyotish.model.Afflictions.Combustion;
import guravenamah.jyotish.model.Afflictions.Grahana;
import guravenamah.jyotish.model.Afflictions.KendradhipatiDosha;
import guravenamah.jyotish.model.Afflictions.Kartari;
import guravenamah.jyotish.model.Afflictions.MaranaKarakaSthana;
import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Conventions;
import guravenamah.jyotish.model.Dignity;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.GrahaPosition;
import guravenamah.jyotish.model.Lordship;
import guravenamah.jyotish.model.Lordship.FunctionalNature;
import guravenamah.jyotish.rules.AfflictionRules;

import java.util.List;

public final class ParashariAfflictionCalculator implements AfflictionCalculator {
    private final Conventions conventions;
    private final NaturalNatureCalculator nature;
    private final AspectCalculator aspects;
    private final DignityCalculator dignity;
    private final LordshipCalculator lordship;

    public ParashariAfflictionCalculator(Conventions conventions, NaturalNatureCalculator nature,
                                         AspectCalculator aspects, DignityCalculator dignity,
                                         LordshipCalculator lordship) {
        this.conventions = conventions;
        this.nature = nature;
        this.aspects = aspects;
        this.dignity = dignity;
        this.lordship = lordship;
    }

    @Override
    public Afflictions afflictions(Chart chart, Graha g) {
        GrahaPosition p = chart.position(g);
        return new Afflictions(g, combustion(chart, g), kartariOnHouse(chart, chart.houseOf(g)),
                mks(chart, g), kendradhipati(chart, g), grahana(chart, g), p.retrograde());
    }

    Combustion combustion(Chart chart, Graha g) {
        GrahaPosition p = chart.position(g);
        double arc = chart.position(Graha.SUN).longitude().arcTo(p.longitude());
        double distance = Math.min(arc, 360 - arc);
        double orb = AfflictionRules.combustionOrb(g, p.retrograde());
        boolean combust = !Double.isNaN(orb) && distance <= orb;
        double ray = g == Graha.SUN ? 1.0 : distance / 180.0;   // BPHS 7.28-29, rule of three
        return new Combustion(distance, orb, combust, ray);
    }

    /** Kartari: what occupies the 12th and 2nd from the house. */
    @Override
    public Kartari kartariOnHouse(Chart chart, int house) {
        List<Graha> twelfth = chart.bhava(Math.floorMod(house - 2, 12) + 1).occupants();
        List<Graha> second = chart.bhava(Math.floorMod(house, 12) + 1).occupants();
        boolean papa;
        if (conventions.strictPapaKartari()) {
            // BPHS 80.42: direct malefics in the 12th, retrograde malefics in the 2nd (both moving toward the point).
            papa = twelfth.stream().anyMatch(o -> papa(chart, o) && !chart.position(o).retrograde())
                    && second.stream().anyMatch(o -> papa(chart, o) && chart.position(o).retrograde());
        } else {
            papa = twelfth.stream().anyMatch(o -> papa(chart, o))
                    && second.stream().anyMatch(o -> papa(chart, o));
        }
        boolean shubha = twelfth.stream().anyMatch(o -> shubha(chart, o))
                && second.stream().anyMatch(o -> shubha(chart, o));
        int papaSides = (twelfth.stream().anyMatch(o -> papa(chart, o)) ? 1 : 0)
                + (second.stream().anyMatch(o -> papa(chart, o)) ? 1 : 0);
        int shubhaSides = (twelfth.stream().anyMatch(o -> shubha(chart, o)) ? 1 : 0)
                + (second.stream().anyMatch(o -> shubha(chart, o)) ? 1 : 0);
        return new Kartari(papa, shubha, papaSides, shubhaSides);
    }

    /** Malefic for kartari: natural by default, or functional by lagna ({@link Conventions.KartariNature}). */
    boolean papa(Chart chart, Graha o) {
        if (yogakaraka(chart, o)) return false;
        FunctionalNature f = functional(chart, o);
        return f != null ? f == FunctionalNature.MALEFIC : nature.isMalefic(chart, o);
    }

    boolean shubha(Chart chart, Graha o) {
        if (yogakaraka(chart, o)) return true;
        FunctionalNature f = functional(chart, o);
        return f != null ? f == FunctionalNature.BENEFIC : nature.isBenefic(chart, o);
    }

    /** A yogakaraka always counts as a benefic (Tushar, 2026-12-04), whatever its natural nature. */
    boolean yogakaraka(Chart chart, Graha o) {
        return !o.isNode() && lordship.lordship(chart, o).has(Lordship.Role.YOGAKARAKA);
    }

    /** The functional verdict when the convention asks for it and it is clear-cut; null means use natural nature. */
    private FunctionalNature functional(Chart chart, Graha o) {
        if (conventions.kartariNature() != Conventions.KartariNature.FUNCTIONAL || o.isNode()) return null;
        FunctionalNature f = lordship.lordship(chart, o).nature();
        return f == FunctionalNature.BENEFIC || f == FunctionalNature.MALEFIC ? f : null;
    }

    MaranaKarakaSthana mks(Chart chart, Graha g) {
        int house = AfflictionRules.maranaKarakaSthana(g);
        boolean in = chart.houseOf(g) == house;
        if (!in) return new MaranaKarakaSthana(house, false, false);
        boolean maleficJoin = chart.bhava(house).occupants().stream().anyMatch(o -> o != g && !yogakaraka(chart, o) && nature.isMalefic(chart, o));
        boolean maleficAspect = aspects.aspectsOnHouse(chart, house).stream()
                .anyMatch(a -> a.isFull() && a.from() != g && !yogakaraka(chart, a.from()) && nature.isMalefic(chart, a.from()));
        Dignity d = dignity.dignity(chart, g);
        boolean badSign = d == Dignity.ENEMY || d == Dignity.GREAT_ENEMY || d == Dignity.DEBILITATED;
        return new MaranaKarakaSthana(house, true, maleficJoin || maleficAspect || badSign);
    }

    Grahana grahana(Chart chart, Graha g) {
        if (g != Graha.SUN && g != Graha.MOON) return Grahana.NOT_APPLICABLE;
        GrahaPosition p = chart.position(g);
        Graha nearest = null;
        double best = Double.NaN;
        boolean sameSign = false;
        for (Graha node : new Graha[]{Graha.RAHU, Graha.KETU}) {
            GrahaPosition n = chart.position(node);
            if (n == null) continue;
            double arc = p.longitude().arcTo(n.longitude());
            double d = Math.min(arc, 360 - arc);
            boolean same = n.longitude().rashi() == p.longitude().rashi();
            // A node in the same sign wins; otherwise the nearer node (the two are 180° apart).
            if (nearest == null || same || (!sameSign && d < best)) {
                nearest = node;
                best = d;
                sameSign = same;
            }
        }
        if (nearest == null) return Grahana.NOT_APPLICABLE;
        double orb = conventions.grahanaOrb();
        boolean present = orb <= 0 ? sameSign : best <= orb;
        return new Grahana(nearest, best, sameSign, present);
    }

    KendradhipatiDosha kendradhipati(Chart chart, Graha g) {
        int rank = AfflictionRules.kendradhipatiRank(g);
        if (rank == 0) return new KendradhipatiDosha(false, 0);
        List<Integer> owned = chart.housesOwnedBy(g);
        boolean trikona = owned.contains(1) || owned.contains(5) || owned.contains(9);
        int houseRank = owned.contains(10) ? 3 : owned.contains(7) ? 2 : owned.contains(4) ? 1 : 0;
        if (houseRank == 0 || trikona) return new KendradhipatiDosha(false, 0);
        return new KendradhipatiDosha(true, rank * 3 + houseRank);
    }
}
