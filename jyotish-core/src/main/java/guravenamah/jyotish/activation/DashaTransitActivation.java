package guravenamah.jyotish.activation;

import guravenamah.jyotish.Parashari;
import guravenamah.jyotish.calc.impl.ParashariTransitCalculator;
import guravenamah.jyotish.model.Ashtakavarga;
import guravenamah.jyotish.model.CharaKarakas;
import guravenamah.jyotish.model.BirthData;
import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Dasa;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.GrahaPosition;
import guravenamah.jyotish.model.Rashi;
import guravenamah.jyotish.model.Transit;
import guravenamah.jyotish.model.Varga;
import guravenamah.jyotish.rules.AspectRules;
import guravenamah.jyotish.scoring.FiveLayerScorer;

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
 * <p><b>Dasha.</b> For each running lord (MD weight 1, AD 0.6, PD 0.35): the houses it owns and the house it
 * occupies (1.0 each); the houses owned by planets conjunct it (0.5); the houses it fully aspects (0.5) and the
 * houses owned by planets sitting there (0.3); the house its dispositor occupies (0.3), and for Rahu or Ketu the
 * houses the dispositor owns (0.75); the houses the dispositor fully aspects (0.3); the house of the lord's
 * chara karaka role, e.g. Darakaraka the 7th (0.4, and 0.2 for the dispositor's role); the house the lord occupies
 * in the navamsa, counted from the D9 lagna (0.3); the houses it is fixed
 * karaka of, BPHS 32 (0.3). Each contribution's heat mixes the lord's direction, -(0.5 natural + 0.5 functional),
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
    /** House each chara karaka role signifies: Atma 1, Amatya 10, Bhratru 3, Matru 4, Pitru 9, Putra 5, Gnati 6, Dara 7. */
    static final int[] KARAKA_HOUSE = {1, 10, 3, 4, 9, 5, 6, 7};
    static final Map<Graha, Double> TRANSIT_WEIGHT = new LinkedHashMap<>();
    static final Graha[] HOUSE_KARAKA = {SUN, JUPITER, MARS, MOON, JUPITER, MARS, VENUS, SATURN, JUPITER, MERCURY,
            JUPITER, SATURN};

    static {
        TRANSIT_WEIGHT.put(SUN, 0.25);
        TRANSIT_WEIGHT.put(MARS, 0.45);
        TRANSIT_WEIGHT.put(JUPITER, 1.0);
        TRANSIT_WEIGHT.put(SATURN, 1.0);
        TRANSIT_WEIGHT.put(RAHU, 0.8);
        TRANSIT_WEIGHT.put(KETU, 0.6);
    }

    private final Parashari p;
    private final FiveLayerScorer scorer;

    public DashaTransitActivation(Parashari p) {
        this.p = p;
        this.scorer = new FiveLayerScorer(p);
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
        for (int i = 0; i < running.size() && i < 3; i++) {
            Graha lord = running.get(i).lord();
            double bias = 0;
            if (i > 0) {
                Graha up = running.get(i - 1).lord();
                LordRelation r = LordRelation.of(up, lord, c.position(up).rashi().countTo(c.position(lord).rashi()));
                relations.add(r);
                bias = r.bias();
            }
            dashaLord(nr, lord, LEVEL_WEIGHT[i], LEVEL[i] + " " + name(lord), bias, dasha);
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

    private void dashaLord(NatalReading nr, Graha lord, double w, String tag, double bias, Acc[] acc) {
        Chart c = nr.chart();
        double hl = nr.heat(lord);
        int home = c.houseOf(lord);
        for (int h : c.housesOwnedBy(lord)) acc[h].add(w, mix(hl, h, 0.6, bias), () -> tag + " owns this house");
        acc[home].add(w, mix(hl, home, 0.6, bias), () -> tag + " sits here");
        for (Graha o : c.bhava(home).occupants()) {
            if (o == lord) continue;
            for (int h : c.housesOwnedBy(o)) {
                acc[h].add(0.5 * w, mix(nr.heat(o), h, 0.6, bias), () -> name(o) + " joins " + tag + " and owns this house");
            }
        }
        for (int d = 2; d <= 12; d++) {
            if (AspectRules.strength(lord, d, p.conventions()) < 1) continue;
            int a = plus(home, d);
            int dd = d;
            acc[a].add(0.5 * w, mix(hl, a, 0.7, bias), () -> tag + " aspects this house (" + ordinal(dd) + ")");
            for (Graha o : c.bhava(a).occupants()) {
                if (o == lord) continue;
                for (int h : c.housesOwnedBy(o)) {
                    acc[h].add(0.3 * w, mix(nr.heat(o), h, 0.6, bias), () -> tag + " aspects " + name(o) + ", who owns this house");
                }
            }
        }
        Graha disp = c.position(lord).rashi().lord();
        if (disp != lord) {
            int dh = c.houseOf(disp);
            acc[dh].add(0.3 * w, mix(nr.heat(disp), dh, 0.6, bias), () -> name(disp) + ", dispositor of " + tag + ", sits here");
            for (int d = 2; d <= 12; d++) {
                if (AspectRules.strength(disp, d, p.conventions()) < 1) continue;
                int a = plus(dh, d);
                int dd = d;
                acc[a].add(0.3 * w, mix(nr.heat(disp), a, 0.6, bias), () -> name(disp) + ", dispositor of " + tag + ", aspects this house (" + ordinal(dd) + ")");
            }
            charaKaraka(nr, disp, 0.2 * w, bias, acc, name(disp) + ", dispositor of " + tag + ",");
            if (lord.isNode()) {
                // A node gives the results of its dispositor (common reading, no BPHS verse).
                for (int h : c.housesOwnedBy(disp)) {
                    acc[h].add(0.75 * w, mix(nr.heat(disp), h, 0.6, bias), () -> tag + " acts for its dispositor " + name(disp) + ", lord of this house");
                }
            }
        }
        charaKaraka(nr, lord, 0.4 * w, bias, acc, tag);
        int d9 = nr.navamsa().houseOf(lord);
        acc[d9].add(0.3 * w, mix(hl, d9, 0.6, bias), () -> tag + " sits in the " + ordinal(d9) + " of the navamsa");
        for (int h = 1; h <= 12; h++) {
            if (HOUSE_KARAKA[h - 1] == lord) acc[h].add(0.3 * w, mix(hl, h, 0.6, bias), () -> tag + " is karaka of this house");
        }
    }

    /** A planet holding a chara karaka role lights the house of that role (Darakaraka the 7th, and so on). */
    private static void charaKaraka(NatalReading nr, Graha g, double w, double bias, Acc[] acc, String tag) {
        CharaKarakas ck = nr.karakas();
        for (CharaKarakas.Role r : CharaKarakas.Role.values()) {
            if (!ck.karakas().getOrDefault(r, List.of()).contains(g)) continue;
            int h = KARAKA_HOUSE[r.ordinal()];
            String role = r.name().charAt(0) + r.name().substring(1).toLowerCase() + "karaka";
            acc[h].add(w, mix(nr.heat(g), h, 0.6, bias), () -> tag + " is " + role + ", signifying this house");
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
        String s = g.name();
        return s.charAt(0) + s.substring(1).toLowerCase();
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
