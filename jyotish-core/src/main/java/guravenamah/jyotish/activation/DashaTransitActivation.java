package guravenamah.jyotish.activation;

import guravenamah.jyotish.Parashari;
import guravenamah.jyotish.calc.impl.ParashariTransitCalculator;
import guravenamah.jyotish.model.Ashtakavarga;
import guravenamah.jyotish.model.CharaKarakas;
import guravenamah.jyotish.model.BirthData;
import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Dasa;
import guravenamah.jyotish.model.Dignity;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.GrahaPosition;
import guravenamah.jyotish.model.Rashi;
import guravenamah.jyotish.model.Transit;
import guravenamah.jyotish.model.Varga;
import guravenamah.jyotish.rules.AspectRules;
import guravenamah.jyotish.rules.KarakaRules;
import guravenamah.jyotish.rules.ShadbalaRules;
import guravenamah.jyotish.scoring.FiveLayerScorer;
import guravenamah.jyotish.scoring.PlanetScore;
import guravenamah.jyotish.scoring.ChartScore;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static guravenamah.jyotish.model.Graha.*;

/**
 * House heat from the running Vimshottari lords and the transits, as Tushar framed it (2026-12-05).
 * Not a BPHS procedure: every weight here is [Invented] and meant to be tuned on real charts.
 *
 * <p><b>Dasha.</b> For each running lord (MD weight 1, AD 0.6, PD 0.35), its ties to each house, graded as Tushar
 * set them (2026-12-06): sits there (1) &gt; fully aspects it (2/3) &gt; only owns it (1/3). A house with two
 * ties gets both, so a house the lord aspects and owns outranks one it only aspects (a house aspected by its own
 * lord prospers, BPHS 11.14-16). The planets the lord fully aspects pass on their own ties the same way at 0.45:
 * the houses they aspect, the houses they own, and the house they sit in when it is their own sign. So a house
 * the aspected planet both owns and aspects comes before one it only owns. Aspects between planets are credited
 * to the dashas of the planets concerned, Phaladeepika 20.21. Then: the houses owned by planets conjunct the lord
 * (0.5); for Rahu or Ketu the houses their dispositor owns (0.75); the house of the lord's chara karaka role,
 * e.g. Darakaraka the 7th (0.4, and 0.2 for the dispositor's role); the house the lord occupies in the navamsa,
 * counted from the D9 lagna (0.3); the houses it is fixed karaka of, BPHS 32 (0.3).
 *
 * <p>All a lord gives is scaled by its strength: a vargottama lord gives 1.25 (the dasha of a vargottama planet
 * gives favourable results, Phaladeepika 20.22). A lord in an upachaya house (3, 6, 10, 11) gives results that
 * grow through its period, from 0.75 of its weight at the start to 1.25 at the end. Yogakaraka is not here: it
 * makes results favourable, which the heat holds through the functional score.
 *
 * <p><b>Antardasha.</b> Besides its own ties, the antardasha lord brings the results BPHS names for it in that
 * dasha, when it meets the verse's condition (its dignity, its place from the lagna and from the dasha lord, its
 * company), in the part of the antardasha the verse gives: {@link AntardashaRules}, chapters 56 and 57 so far.
 * Each result lights its houses like an aspect tie of the antardasha lord, cool if BPHS counts it good, hot if not.
 * So a sub-period whose lord meets BPHS's conditions counts for more than one whose lord meets none.
 *
 * <p>Each contribution's heat mixes the lord's direction, -(0.5 natural + 0.5 functional),
 * with the kind of house (dusthana hot, trikona cool). The AD is read from the MD and the PD from the AD:
 * 2/12 and 6/8 push the lower lord's heat up by 0.35, kendras and trines pull it down by 0.25.
 *
 * <p><b>Transits</b> are triggers: Sun 0.25, Mars 0.45, Jupiter 1, Saturn 1, Rahu 0.8, Ketu 0.6 on the house
 * occupied and half that on houses fully aspected; a transit over or aspecting a natal planet adds half its weight
 * to the houses that planet owns. When Jupiter and Saturn both reach a house or its lord (double transit), the house
 * gets 1.0 more. Heat mixes the planet's direction (natural, plus its natal
 * functional score) with its own BAV bindus in that sign (SAV for the nodes): 4 bindus is neutral, 0 is hot,
 * 8 is cool. Every transit weight is multiplied by (1 + dasha activation of the house), so transits count most
 * where the dasha has already lit the house. A transit within 3° of a natal planet adds 0.3 of its weight.
 */
public final class DashaTransitActivation {
    static final double[] LEVEL_WEIGHT = {1, 0.6, 0.35};
    /**
     * Raw weight at which a house counts as half lit: activation = raw² / (raw² + half²). Set from the spread over
     * three charts across 80 years, so a typical month's median house reads about 0.3 and the top tenth above 0.6.
     */
    static final double DASHA_HALF = 1.3, TRANSIT_HALF = 2.5;
    static final String[] LEVEL = {"MD", "AD", "PD"};
    /** A planet's ties to a house: sits there, fully aspects it, only owns it. Ties to one house add up. */
    static final double SITS = 1, ASPECTS = 2 / 3.0, OWNS = 1 / 3.0;
    /** Planets the lord fully aspects pass on their own ties at this fraction. */
    static final double CHAIN = 0.45;
    /** Strength of a vargottama lord, and the swing of a lord in an upachaya house over its period (0.75..1.25). */
    static final double VARGOTTAMA = 1.25, GROWTH = 0.25;
    /** A result BPHS names for the antardasha lights its houses like an aspect tie of that lord. */
    static final double THEME = ASPECTS;
    /** House each chara karaka role signifies: Atma 1, Amatya 10, Bhratru 3, Matru 4, Pitru 9, Putra 5, Gnati 6, Dara 7. */
    static final int[] KARAKA_HOUSE = {1, 10, 3, 4, 9, 5, 6, 7};
    static final Map<Graha, Double> TRANSIT_WEIGHT = new LinkedHashMap<>();

    static {
        TRANSIT_WEIGHT.put(SUN, 0.25);
        TRANSIT_WEIGHT.put(MARS, 0.45);
        TRANSIT_WEIGHT.put(JUPITER, 1.0);
        TRANSIT_WEIGHT.put(SATURN, 1.0);
        TRANSIT_WEIGHT.put(RAHU, 0.8);
        TRANSIT_WEIGHT.put(KETU, 0.6);
    }

    /** How a dasha lord's strength and direction are read. */
    public enum LordReading {
        /** Strength from vargottama and dignity points; direction from natural and functional nature. The default. */
        DIGNITY(0),
        /**
         * Experiment: the mahadasha and antardasha lords take their strength from the Planet Strength Model's E and
         * their direction from its net result R (heat = -R); the pratyantardasha lord as by default.
         */
        PLANET_SCORE(2),
        /** Experiment: as {@link #PLANET_SCORE}, for the pratyantardasha lord as well. */
        PLANET_SCORE_ALL_LEVELS(3);

        final int levels;

        LordReading(int levels) {
            this.levels = levels;
        }
    }

    private final Parashari p;
    private final FiveLayerScorer scorer;
    private final LordReading reading;

    public DashaTransitActivation(Parashari p) {
        this(p, LordReading.DIGNITY);
    }

    public DashaTransitActivation(Parashari p, LordReading reading) {
        this.p = p;
        this.scorer = new FiveLayerScorer(p);
        this.reading = reading;
    }

    /** Reads a timed birth chart once: dasha to pratyantardasha, ashtakavarga, natures. */
    public NatalReading read(Chart natal) {
        Map<Graha, Double> f = new EnumMap<>(Graha.class), n = new EnumMap<>(Graha.class);
        for (Graha g : Graha.values()) {
            f.put(g, scorer.functional(natal, g));
            n.put(g, scorer.sign(natal, g));
        }
        return new NatalReading(natal, p.vimshottari().vimshottari(natal, 3), p.ashtakavarga().ashtakavarga(natal), f, n,
                p.charaKarakas().charaKarakas(natal), p.vargas().varga(natal, Varga.D9));
    }

    /** @param reasons false skips the reason texts (used for timelines) */
    public Activation at(NatalReading nr, Instant when, boolean reasons) {
        Chart c = nr.chart();
        Acc[] dasha = accs(reasons, DASHA_HALF), transit = accs(reasons, TRANSIT_HALF);

        List<Dasa> running = nr.dasha().runningAt(toJd(when));
        List<LordRelation> relations = new ArrayList<>();
        ChartScore score = reading.levels > 0 ? scorer.score(c) : null;
        for (int i = 0; i < running.size() && i < 3; i++) {
            Graha lord = running.get(i).lord();
            double bias = 0;
            if (i > 0) {
                Graha up = running.get(i - 1).lord();
                LordRelation r = LordRelation.of(up, lord, c.position(up).rashi().countTo(c.position(lord).rashi()));
                relations.add(r);
                bias = r.bias();
            }
            Dasa d = running.get(i);
            double part = (toJd(when) - d.startJd()) / (d.endJd() - d.startJd());
            PlanetScore ps = i < reading.levels ? score.planets().get(lord) : null;
            double w = LEVEL_WEIGHT[i] * (ps != null ? ps.e() : strength(nr, lord)) * growth(c, lord, part);
            double hl = ps != null ? clip(-ps.r()) : nr.heat(lord);
            dashaLord(nr, lord, hl, w, LEVEL[i] + " " + name(lord), bias, dasha);
            if (i == 1) antardasha(nr, running.get(0).lord(), lord, hl, part, w, bias, dasha);
        }

        Chart sky = sky(when);
        List<Transit> transits = new ArrayList<>();
        Ashtakavarga av = nr.ashtakavarga();
        Map<Graha, Double> heats = new EnumMap<>(Graha.class);
        for (Map.Entry<Graha, Double> e : TRANSIT_WEIGHT.entrySet()) {
            Graha g = e.getKey();
            double w = e.getValue();
            GrahaPosition pos = sky.position(g);
            Rashi s = pos.rashi();
            int h = c.houseOf(s);
            int bav = g.isNode() ? -1 : av.bav(g, s);
            int sav = av.sav(s);
            double bindu = bav >= 0 ? clip((4 - bav) / 4.0) : clip((28 - sav) / 8.0);
            double nature = -(0.5 * (g == JUPITER ? 1 : -1) + 0.5 * nr.functional().get(g));
            double heat = clip(0.6 * nature + 0.4 * bindu);
            heats.put(g, heat);
            List<Graha> over = new ArrayList<>();
            for (Graha n : Graha.values()) {
                GrahaPosition np = c.position(n);
                if (np.rashi() == s && Math.abs(np.longitude().degreeInSign() - pos.longitude().degreeInSign())
                        <= ParashariTransitCalculator.CONJUNCTION_ORB) over.add(n);
            }
            transits.add(new Transit(when, g, pos.longitude(), !g.isNode() && pos.retrograde(), h,
                    nr.chart().position(MOON).rashi().countTo(s), bav, sav, List.copyOf(over)));

            double trig = 1 + dasha[h].activation();
            String bindus = bav >= 0 ? bav + " of 8 bindus" : "SAV " + sav;
            transit[h].add(w * trig, heat, () -> name(g) + " transits here, " + bindus
                    + (trig > 1.3 ? ", dasha already lit: trigger" : ""));
            for (Graha n : over) transit[h].add(0.3 * w, heat, () -> name(g) + " crosses natal " + name(n));
            touchLords(nr, c.bhava(h).occupants(), g, w, heat, dasha, transit, "transits over");
            for (int d = 2; d <= 12; d++) {
                if (AspectRules.strength(g, d, p.conventions()) < 1) continue;
                int a = plus(h, d);
                double ta = 1 + dasha[a].activation();
                int dd = d;
                transit[a].add(0.5 * w * ta, heat, () -> name(g) + " aspects from house " + h + " (" + ordinal(dd) + ")");
                touchLords(nr, c.bhava(a).occupants(), g, 0.5 * w, heat, dasha, transit, "aspects");
            }
        }

        doubleTransit(c, sky, heats, dasha, transit);

        List<HouseHeat> houses = new ArrayList<>(12);
        for (int h = 1; h <= 12; h++) houses.add(new HouseHeat(h, dasha[h].layer(), transit[h].layer()));
        return new Activation(when, List.copyOf(running.subList(0, Math.min(3, running.size()))),
                List.copyOf(relations), List.copyOf(houses), List.copyOf(transits));
    }

    /**
     * Double transit (K. N. Rao's timing rule, later practice): when Jupiter and Saturn both reach a house or its
     * lord, by occupation or full aspect, the house gets 1.0 more, times (1 + dasha activation).
     */
    private void doubleTransit(Chart natal, Chart sky, Map<Graha, Double> heats, Acc[] dasha, Acc[] transit) {
        boolean[] jup = reach(natal, sky, JUPITER), sat = reach(natal, sky, SATURN);
        double heat = 0.5 * (heats.get(JUPITER) + heats.get(SATURN));
        for (int h = 1; h <= 12; h++) {
            int lordHouse = natal.houseOf(natal.bhava(h).lord());
            if ((jup[h] || jup[lordHouse]) && (sat[h] || sat[lordHouse])) {
                transit[h].add(1 + dasha[h].activation(), heat, () -> "Double transit: Jupiter and Saturn both reach this house or its lord");
            }
        }
    }

    /** Houses 1..12 a transiting graha occupies or fully aspects. */
    private boolean[] reach(Chart natal, Chart sky, Graha g) {
        boolean[] r = new boolean[13];
        int h = natal.houseOf(sky.position(g).rashi());
        r[h] = true;
        for (int d = 2; d <= 12; d++) if (AspectRules.strength(g, d, p.conventions()) >= 1) r[plus(h, d)] = true;
        return r;
    }

    /**
     * A transit over or aspecting a natal planet stirs the houses that planet owns (double transit on a house's
     * lord as well as on the house), at 0.5 of the transit's weight.
     */
    private static void touchLords(NatalReading nr, List<Graha> natal, Graha g, double w, double heat, Acc[] dasha,
                                   Acc[] transit, String verb) {
        for (Graha o : natal) {
            for (int h : nr.chart().housesOwnedBy(o)) {
                double trig = 1 + dasha[h].activation();
                transit[h].add(0.5 * w * trig, heat, () -> name(g) + " " + verb + " natal " + name(o) + ", lord of this house");
            }
        }
    }

    /** @param hl the lord's own direction: its heat, or -R under {@link LordReading#PLANET_SCORE} */
    private void dashaLord(NatalReading nr, Graha lord, double hl, double w, String tag, double bias, Acc[] acc) {
        Chart c = nr.chart();
        int home = c.houseOf(lord);
        for (int h = 1; h <= 12; h++) {
            Ties t = ties(c, lord, h, false);
            if (t.amount() == 0) continue;
            acc[h].add(t.amount() * w, mix(hl, h, t.sits() || t.owns() ? 0.6 : 0.7, bias), () -> tag + " " + t.direct());
        }
        for (Graha o : c.bhava(home).occupants()) {
            if (o == lord) continue;
            for (int h : c.housesOwnedBy(o)) {
                acc[h].add(0.5 * w, mix(nr.heat(o), h, 0.6, bias), () -> name(o) + " joins " + tag + " and owns this house");
            }
        }
        for (int d = 2; d <= 12; d++) {
            if (AspectRules.strength(lord, d, p.conventions()) < 1) continue;
            for (Graha o : c.bhava(plus(home, d)).occupants()) {
                if (o == lord) continue;
                for (int h = 1; h <= 12; h++) {
                    Ties t = ties(c, o, h, true);
                    if (t.amount() == 0) continue;
                    acc[h].add(CHAIN * t.amount() * w, mix(nr.heat(o), h, 0.6, bias), () -> tag + " aspects " + name(o) + ", " + t.passed());
                }
            }
        }
        Graha disp = c.position(lord).rashi().lord();
        if (disp != lord) {
            charaKaraka(nr, disp, nr.heat(disp), 0.2 * w, bias, acc, name(disp) + ", dispositor of " + tag + ",");
            if (lord.isNode()) {
                // A node gives the results of its dispositor (common reading, no BPHS verse).
                for (int h : c.housesOwnedBy(disp)) {
                    acc[h].add(0.75 * w, mix(nr.heat(disp), h, 0.6, bias), () -> tag + " acts for its dispositor " + name(disp) + ", lord of this house");
                }
            }
        }
        charaKaraka(nr, lord, hl, 0.4 * w, bias, acc, tag);
        int d9 = nr.navamsa().houseOf(lord);
        acc[d9].add(0.3 * w, mix(hl, d9, 0.6, bias), () -> tag + " sits in the " + ordinal(d9) + " of the navamsa");
        for (int h = 1; h <= 12; h++) {
            if (KarakaRules.ofHouse(h) == lord) acc[h].add(0.3 * w, mix(hl, h, 0.6, bias), () -> tag + " is karaka of this house");
        }
    }

    /**
     * The results BPHS gives this antardasha in this dasha, where the antardasha lord meets the verse's condition
     * and the moment is in the part of the antardasha the verse names: each result lights its houses at THEME of
     * the antardasha's weight, in the direction {@link #verseTone} gives.
     */
    private void antardasha(NatalReading nr, Graha md, Graha ad, double adHeat, double part, double w, double bias, Acc[] acc) {
        AntardashaRules.Ctx x = new AntardashaRules.Ctx(p, nr, md, ad);
        for (AntardashaRules.Rule r : AntardashaRules.matching(x)) {
            if (!r.part().covers(part)) continue;
            boolean byDignity = AntardashaRules.onDignityAlone(r, x);
            String note = byDignity && r.good() ? " (on dignity alone: strength, toned by nature)" : "";
            Map<Integer, List<String>> houses = new java.util.TreeMap<>();
            for (AntardashaRules.Theme t : r.themes()) {
                for (int h : t.houses) houses.computeIfAbsent(h, k -> new ArrayList<>()).add(t.label);
            }
            double tone = verseTone(r, byDignity, adHeat);
            houses.forEach((h, labels) -> acc[h].add(THEME * w, clip(0.7 * tone + 0.3 * houseHeat(h) + bias),
                    () -> "BPHS " + r.verses() + ": AD " + name(ad) + " " + r.when() + ", " + String.join(", ", labels)
                            + note));
        }
    }

    /**
     * How a planet is tied to a house. For a planet the dasha lord aspects ({@code passed}), the house it sits in
     * counts only when it owns it: otherwise that house is the lord's own aspect, already counted.
     */
    private Ties ties(Chart c, Graha g, int h, boolean passed) {
        int home = c.houseOf(g);
        boolean owns = c.housesOwnedBy(g).contains(h);
        int d = (h - home + 12) % 12 + 1;
        boolean aspects = d > 1 && AspectRules.strength(g, d, p.conventions()) >= 1;
        return new Ties(home == h && (!passed || owns), aspects ? d : 0, owns);
    }

    /** @param aspect the aspect's count from the planet (7 for the 7th), 0 if none */
    record Ties(boolean sits, int aspect, boolean owns) {
        double amount() {
            return (sits ? SITS : 0) + (aspect > 0 ? ASPECTS : 0) + (owns ? OWNS : 0);
        }

        /** Said of the dasha lord: "sits here", "aspects and owns this house (7th)". */
        String direct() {
            if (sits) return owns ? "sits here and owns it" : "sits here";
            if (aspect > 0) return "aspects " + (owns ? "and owns " : "") + "this house (" + ordinal(aspect) + ")";
            return "owns this house";
        }

        /** Said of a planet the dasha lord aspects: "who aspects and owns this house (7th)". */
        String passed() {
            if (sits) return "who sits in and owns this house";
            if (aspect > 0) return "who aspects " + (owns ? "and owns " : "") + "this house (" + ordinal(aspect) + ")";
            return "who owns this house";
        }
    }

    /**
     * BPHS's points for the dignities that are strength (confirmed/dignity-and-strength.md): exalted 60, uchcha bala
     * at its peak (27.1); moolatrikona 45 and own sign 30, saptavargaja bala (27.2-4). Other dignities add nothing.
     */
    public static double dignityPoints(Dignity d) {
        return switch (d) {
            case EXALTED -> 60;
            case MOOLATRIKONA, OWN_SIGN -> ShadbalaRules.saptavargajaPoints(d);
            default -> 0;
        };
    }

    /**
     * Strength of a dasha lord: 1, plus VARGOTTAMA - 1 when it holds the same sign in the navamsa as in the birth
     * chart, plus the same amount scaled by its birth-chart dignity's points out of 60. Full exaltation then counts
     * as much as vargottama, moolatrikona 3/4 of it, own sign 1/2. The parts add, as BPHS adds a graha's strengths.
     */
    double strength(NatalReading nr, Graha g) {
        double vargottama = nr.navamsa().sign(g) == nr.chart().position(g).rashi() ? VARGOTTAMA - 1 : 0;
        Dignity d = p.dignity().dignity(nr.chart(), g);
        return 1 + vargottama + (VARGOTTAMA - 1) * (d == null ? 0 : dignityPoints(d)) / 60;
    }

    /**
     * The direction a BPHS verse gives its houses: cool (-1) when BPHS counts the result good, hot (+1) when not. A
     * good verse that holds only on the lord's dignity takes the lord's own heat: dignity is strength, not benefic
     * nature (confirmed/dignity-and-strength.md).
     */
    static double verseTone(AntardashaRules.Rule r, boolean onDignityAlone, double heat) {
        if (r.good() && onDignityAlone) return heat;
        return r.good() ? -1 : 1;
    }

    /**
     * A lord in an upachaya house (3, 6, 10, 11) gives results that grow through its period:
     * 1 - GROWTH at the start ({@code fraction} 0), 1 + GROWTH at the end (1). Any other lord: 1.
     */
    static double growth(Chart c, Graha g, double fraction) {
        if (!c.bhava(c.houseOf(g)).isUpachaya()) return 1;
        return 1 + GROWTH * (2 * Math.max(0, Math.min(1, fraction)) - 1);
    }

    /** A planet holding a chara karaka role lights the house of that role (Darakaraka the 7th, and so on). */
    private static void charaKaraka(NatalReading nr, Graha g, double heat, double w, double bias, Acc[] acc, String tag) {
        CharaKarakas ck = nr.karakas();
        for (CharaKarakas.Role r : CharaKarakas.Role.values()) {
            if (!ck.karakas().getOrDefault(r, List.of()).contains(g)) continue;
            int h = KARAKA_HOUSE[r.ordinal()];
            String role = r.name().charAt(0) + r.name().substring(1).toLowerCase() + "karaka";
            acc[h].add(w, mix(heat, h, 0.6, bias), () -> tag + " is " + role + ", signifying this house");
        }
    }

    /** Kind of house: dusthana +1, upachaya 3/11 +0.3, trikona -1, kendra -0.5, 2nd 0. */
    static double houseHeat(int h) {
        return switch (h) {
            case 6, 8, 12 -> 1;
            case 3, 11 -> 0.3;
            case 1, 5, 9 -> -1;
            case 4, 7, 10 -> -0.5;
            default -> 0;
        };
    }

    static double mix(double lordHeat, int house, double k, double bias) {
        return clip(k * lordHeat + (1 - k) * houseHeat(house) + bias);
    }

    private Chart sky(Instant when) {
        LocalDateTime t = LocalDateTime.ofInstant(when, ZoneOffset.UTC);
        return p.charts().build(new BirthData("transit", t.toLocalDate(), t.toLocalTime(), "UTC", 0, 0, null));
    }

    static double toJd(Instant t) {
        return t.toEpochMilli() / 86400000.0 + 2440587.5;
    }

    static int plus(int house, int distance) {
        return (house - 1 + distance - 1) % 12 + 1;
    }

    static double clip(double x) {
        return Math.max(-1, Math.min(1, x));
    }

    static String name(Graha g) {
        return g.western();
    }

    static String ordinal(int n) {
        return n + (n == 1 ? "st" : n == 2 ? "nd" : n == 3 ? "rd" : "th");
    }

    private static Acc[] accs(boolean reasons, double half) {
        Acc[] a = new Acc[13];
        for (int i = 1; i <= 12; i++) a[i] = new Acc(reasons, half);
        return a;
    }

    /** Running sum for one house. */
    private static final class Acc {
        final boolean reasons;
        final double half;
        double raw, weighted;
        final List<Reason> why = new ArrayList<>();

        Acc(boolean reasons, double half) {
            this.reasons = reasons;
            this.half = half;
        }

        void add(double amount, double heat, java.util.function.Supplier<String> text) {
            raw += amount;
            weighted += amount * heat;
            if (reasons) why.add(new Reason(text.get(), amount, heat));
        }

        double activation() {
            return raw * raw / (raw * raw + half * half);
        }

        Layer layer() {
            List<Reason> sorted = new ArrayList<>(why);
            sorted.sort((x, y) -> Double.compare(y.amount(), x.amount()));
            return new Layer(activation(), raw == 0 ? 0 : weighted / raw, raw, List.copyOf(sorted));
        }
    }
}
