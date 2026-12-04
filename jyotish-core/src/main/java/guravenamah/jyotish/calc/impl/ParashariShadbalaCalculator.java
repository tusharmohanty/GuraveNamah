package guravenamah.jyotish.calc.impl;

import guravenamah.jyotish.calc.NaturalNatureCalculator;
import guravenamah.jyotish.calc.RelationshipCalculator;
import guravenamah.jyotish.calc.ShadbalaCalculator;
import guravenamah.jyotish.calc.SkyCalculator;
import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Conventions;
import guravenamah.jyotish.model.Dignity;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.Longitude;
import guravenamah.jyotish.model.Rashi;
import guravenamah.jyotish.model.Shadbala;
import guravenamah.jyotish.model.Sky;
import guravenamah.jyotish.model.Varga;
import guravenamah.jyotish.rules.DignityRules;
import guravenamah.jyotish.rules.ShadbalaRules;
import guravenamah.jyotish.rules.SphutaDrishtiRules;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Shadbala, BPHS ch. 27 as worked in Santhanam's notes (rulebook "Shadbala"). All values in virupas.
 * Choices BPHS leaves open are marked [VARIANT] where they are made.
 */
public final class ParashariShadbalaCalculator implements ShadbalaCalculator {
    static final List<Varga> SAPTAVARGA = List.of(Varga.D1, Varga.D2, Varga.D3, Varga.D7, Varga.D9, Varga.D12,
            Varga.D30);
    /** Hora lords follow the Chaldean order, slowest to fastest, each hour taking the next. */
    static final Graha[] CHALDEAN = {Graha.SATURN, Graha.JUPITER, Graha.MARS, Graha.SUN, Graha.VENUS, Graha.MERCURY,
            Graha.MOON};
    /** Santhanam's abbreviated ahargana: A = Julian day number - this (A = 65295 on 1 June 1984). */
    static final long AHARGANA_EPOCH = 2445853L - 65295L;

    private final Conventions conventions;
    private final RelationshipCalculator relationships;
    private final NaturalNatureCalculator nature;
    private final SkyCalculator skies;

    public ParashariShadbalaCalculator(Conventions conventions, RelationshipCalculator relationships,
                                       NaturalNatureCalculator nature, SkyCalculator skies) {
        this.conventions = conventions;
        this.relationships = relationships;
        this.nature = nature;
        this.skies = skies;
    }

    @Override
    public Map<Graha, Shadbala> shadbala(Chart chart) {
        if (chart.mc() == null) throw new IllegalArgumentException("dig bala needs the MC: build the chart from birth data");
        Sky sky = skies.sky(chart);
        Map<Graha, Shadbala> pre = new EnumMap<>(Graha.class);
        for (Graha g : Graha.SEVEN) pre.put(g, compute(chart, sky, g));
        return yuddha(chart, pre);
    }

    private Shadbala compute(Chart chart, Sky sky, Graha g) {
        Shadbala.Sthana sthana = new Shadbala.Sthana(uccha(chart, g), saptavargaja(chart, g), ojayugma(chart, g),
                kendradi(chart, g), drekkana(chart, g));
        double ayana = ayana(sky, g);
        double paksha = paksha(chart, g);
        Shadbala.Kala kala = new Shadbala.Kala(nathonnata(sky, g), paksha, tribhaga(sky, g), abda(chart, sky, g),
                masa(chart, sky, g), vara(chart, sky, g), hora(chart, sky, g), ayana, 0);
        return new Shadbala(g, sthana, dig(chart, g), kala, chesta(sky, g, ayana, paksha),
                ShadbalaRules.naisargika(g), drik(chart, g), ShadbalaRules.requiredRupas(g));
    }

    // ---- Sthana bala (27.1-7) ----

    /** 27.1: arc from the debilitation point, over 3. */
    static double uccha(double longitude, double debilitationPoint) {
        return arc(longitude, debilitationPoint) / 3.0;
    }

    double uccha(Chart chart, Graha g) {
        DignityRules.Exaltation ex = DignityRules.exaltation(g, conventions);
        double exaltPoint = ex.sign().ordinal() * 30 + ex.degree();
        return uccha(chart.position(g).longitude().degrees(), exaltPoint + 180);
    }

    double saptavargaja(Chart chart, Graha g) {
        double sum = 0;
        for (Varga v : SAPTAVARGA) sum += vargaPoints(relationships, chart, g, v);
        return sum;
    }

    /** Saptavargaja points earned in one varga (27.2-4): moolatrikona (D1 only) 45, own 30, then by friendship. */
    public static double vargaPoints(RelationshipCalculator relationships, Chart chart, Graha g, Varga v) {
        Longitude lon = chart.position(g).longitude();
        DignityRules.Moolatrikona mt = DignityRules.moolatrikona(g);
        Rashi s = ParashariVargaCalculator.sign(lon, v);
        Dignity d;
        if (v == Varga.D1 && mt != null && mt.contains(s, lon.degreeInSign())) d = Dignity.MOOLATRIKONA;
        else if (s.lord() == g) d = Dignity.OWN_SIGN;
        else d = switch (relationships.compound(chart, g, s.lord())) {
            case GREAT_FRIEND -> Dignity.GREAT_FRIEND;
            case FRIEND -> Dignity.FRIEND;
            case NEUTRAL -> Dignity.NEUTRAL;
            case ENEMY -> Dignity.ENEMY;
            case GREAT_ENEMY -> Dignity.GREAT_ENEMY;
        };
        return ShadbalaRules.saptavargajaPoints(d);
    }

    /** 27.5: Moon and Venus in even signs and navamsas, the rest in odd; 15 for each. */
    double ojayugma(Chart chart, Graha g) {
        Longitude lon = chart.position(g).longitude();
        boolean wantsOdd = g != Graha.MOON && g != Graha.VENUS;
        double v = 0;
        if (lon.rashi().isOdd() == wantsOdd) v += 15;
        if (ParashariVargaCalculator.sign(lon, Varga.D9).isOdd() == wantsOdd) v += 15;
        return v;
    }

    double kendradi(Chart chart, Graha g) {
        int h = chart.houseOf(g);
        return switch (h % 3) {
            case 1 -> 60;   // 1, 4, 7, 10
            case 2 -> 30;   // 2, 5, 8, 11
            default -> 15;  // 3, 6, 9, 12
        };
    }

    double drekkana(Chart chart, Graha g) {
        int part = (int) Math.min(2, Math.floor(chart.position(g).longitude().degreeInSign() / 10));
        return part == ShadbalaRules.drekkanaPart(g) ? 15 : 0;
    }

    // ---- Dig bala (27.8) ----

    double dig(Chart chart, Graha g) {
        double asc = chart.lagna().degrees(), mc = chart.mc().degrees();
        double powerless = switch (g) {
            case SUN, MARS -> mc + 180;          // strong in the 10th, nil at the IC
            case JUPITER, MERCURY -> asc + 180;  // strong in the 1st, nil at the descendant
            case MOON, VENUS -> mc;              // strong in the 4th, nil at the MC
            default -> asc;                      // Saturn: strong in the 7th, nil at the ascendant
        };
        return arc(chart.position(g).longitude().degrees(), powerless) / 3.0;
    }

    // ---- Kala bala (27.9-21) ----

    /** Moon, Mars, Saturn strongest at midnight; Sun, Jupiter, Venus at noon; Mercury always 60. */
    double nathonnata(Sky sky, Graha g) {
        double hoursFromNoon = Math.min(12, Math.abs(sky.julianDayUt() - sky.localNoon()) * 24);
        double night = 60 * hoursFromNoon / 12;
        return switch (g) {
            case MOON, MARS, SATURN -> night;
            case SUN, JUPITER, VENUS -> 60 - night;
            default -> 60;
        };
    }

    /** Elongation over 3 for benefics, 60 minus that for malefics; the Moon's is doubled (Santhanam). */
    double paksha(Chart chart, Graha g) {
        double e = arc(chart.position(Graha.MOON).longitude().degrees(), chart.position(Graha.SUN).longitude().degrees());
        double benefic = e / 3.0;
        if (g == Graha.MOON) return 2 * benefic;
        return nature.isBenefic(chart, g) ? benefic : 60 - benefic;
    }

    /** Day thirds: Mercury, Sun, Saturn; night thirds: Moon, Venus, Mars; Jupiter always 60. */
    double tribhaga(Sky sky, Graha g) {
        if (g == Graha.JUPITER) return 60;
        double jd = sky.julianDayUt();
        boolean day = jd >= sky.sunrise() && jd < sky.sunset();
        double start = day ? sky.sunrise() : sky.sunset(), end = day ? sky.sunset() : sky.nextSunrise();
        int third = (int) Math.min(2, Math.floor(3 * (jd - start) / (end - start)));
        Graha[] lords = day ? new Graha[]{Graha.MERCURY, Graha.SUN, Graha.SATURN}
                : new Graha[]{Graha.MOON, Graha.VENUS, Graha.MARS};
        return lords[third] == g ? 60 : 0;
    }

    /** Abbreviated ahargana of the Vedic day (the civil date of its sunrise, local mean time). */
    static long ahargana(Chart chart, Sky sky) {
        double localJd = sky.sunrise() + chart.birthData().longitude() / 360.0;
        long jdn = (long) Math.floor(localJd + 0.5);
        return jdn - AHARGANA_EPOCH;
    }

    /** Santhanam's weekday index (1 = Sunday .. 6 = Friday, 0 = Saturday) to its lord. */
    static Graha weekdayLord(long index) {
        int i = (int) Math.floorMod(index - 1, 7);   // 0 = Sunday
        return ShadbalaRules.WEEKDAY_LORDS[i];
    }

    static Graha abdaLord(long a) {
        return weekdayLord(3 * Math.floorDiv(a, 360) + 1);
    }

    static Graha masaLord(long a) {
        return weekdayLord(2 * Math.floorDiv(a, 30) + 1);
    }

    static Graha varaLord(long a) {
        return weekdayLord(a);
    }

    double abda(Chart chart, Sky sky, Graha g) {
        return abdaLord(ahargana(chart, sky)) == g ? 15 : 0;
    }

    double masa(Chart chart, Sky sky, Graha g) {
        return masaLord(ahargana(chart, sky)) == g ? 30 : 0;
    }

    double vara(Chart chart, Sky sky, Graha g) {
        return varaLord(ahargana(chart, sky)) == g ? 45 : 0;
    }

    /** Equal one-hour horas from sunrise; the first is the day lord's. */
    static Graha horaLord(Graha dayLord, double hoursSinceSunrise) {
        int start = List.of(CHALDEAN).indexOf(dayLord);
        int n = (int) Math.floor(hoursSinceSunrise);
        return CHALDEAN[Math.floorMod(start + n, 7)];
    }

    double hora(Chart chart, Sky sky, Graha g) {
        Graha day = varaLord(ahargana(chart, sky));
        return horaLord(day, (sky.julianDayUt() - sky.sunrise()) * 24) == g ? 60 : 0;
    }

    /** Santhanam: (23°27' ± kranti) x 1.2793; the Sun's is doubled. */
    static double ayana(Graha g, double declination) {
        boolean north = declination >= 0;
        boolean add = switch (g) {
            case SUN, MARS, JUPITER, VENUS -> north;
            case MOON, SATURN -> !north;
            default -> true;
        };
        double v = (23.45 + (add ? 1 : -1) * Math.abs(declination)) * 1.2793;
        return g == Graha.SUN ? 2 * v : v;
    }

    double ayana(Sky sky, Graha g) {
        return ayana(g, sky.declinations().get(g));
    }

    // ---- Chesta bala (27.22-23) ----

    double chesta(Sky sky, Graha g, double ayana, double paksha) {
        // [VARIANT] Sun's chesta = its ayana bala, Moon's = its paksha bala, both undoubled.
        if (g == Graha.SUN) return ayana / 2;
        if (g == Graha.MOON) return paksha / 2;
        double meanSun = sky.meanLongitudes().get(Graha.SUN);
        double helio = sky.meanLongitudes().get(g);
        boolean inner = g == Graha.MERCURY || g == Graha.VENUS;
        double mean = inner ? meanSun : helio;
        double seeghrocca = inner ? helio : meanSun;
        return chestaKendra(seeghrocca, mean, sky.tropicalLongitudes().get(g)) / 3.0;
    }

    /** Seeghrocca minus the average of mean and true longitude, reduced to 0..180. */
    static double chestaKendra(double seeghrocca, double mean, double trueLon) {
        double avg = mean + norm(trueLon - mean) / 2;
        if (norm(trueLon - mean) > 180) avg = mean + (norm(trueLon - mean) - 360) / 2;
        return arc(seeghrocca, avg);
    }

    // ---- Drik bala (27.24-25) ----

    /**
     * [VARIANT] Raman's reading: a quarter of (benefic minus malefic sphuta drishti), except that Jupiter's
     * drishti, and Mercury's when Mercury is benefic, count in full instead of a quarter.
     */
    double drik(Chart chart, Graha g) {
        double to = chart.position(g).longitude().degrees();
        double ben = 0, mal = 0, full = 0;
        for (Graha a : Graha.SEVEN) {
            if (a == g) continue;
            double d = norm(to - chart.position(a).longitude().degrees());
            double v = SphutaDrishtiRules.virupas(a, d);
            boolean benefic = nature.isBenefic(chart, a);
            if (a == Graha.JUPITER || (a == Graha.MERCURY && benefic)) full += v;
            else if (benefic) ben += v;
            else mal += v;
        }
        return (ben - mal) / 4 + full;
    }

    // ---- Yuddha bala (27.20) ----

    /**
     * Mars to Saturn within 1° are at war. [VARIANT] The victor is the one with the higher total; the difference
     * of totals is added to the victor and taken from the loser.
     */
    private Map<Graha, Shadbala> yuddha(Chart chart, Map<Graha, Shadbala> pre) {
        Map<Graha, Double> delta = new EnumMap<>(Graha.class);
        List<Graha> star = List.of(Graha.MARS, Graha.MERCURY, Graha.JUPITER, Graha.VENUS, Graha.SATURN);
        for (int i = 0; i < star.size(); i++) {
            for (int j = i + 1; j < star.size(); j++) {
                Graha a = star.get(i), b = star.get(j);
                double sep = arc(chart.position(a).longitude().degrees(), chart.position(b).longitude().degrees());
                if (sep >= 1) continue;
                double ta = pre.get(a).totalVirupas(), tb = pre.get(b).totalVirupas();
                double diff = Math.abs(ta - tb);
                delta.merge(ta >= tb ? a : b, diff, Double::sum);
                delta.merge(ta >= tb ? b : a, -diff, Double::sum);
            }
        }
        if (delta.isEmpty()) return pre;
        Map<Graha, Shadbala> out = new EnumMap<>(pre);
        delta.forEach((g, d) -> {
            Shadbala s = pre.get(g);
            Shadbala.Kala k = s.kala();
            Shadbala.Kala nk = new Shadbala.Kala(k.nathonnata(), k.paksha(), k.tribhaga(), k.abda(), k.masa(),
                    k.vara(), k.hora(), k.ayana(), d);
            out.put(g, new Shadbala(g, s.sthana(), s.dig(), nk, s.chesta(), s.naisargika(), s.drik(),
                    s.requiredRupas()));
        });
        return out;
    }

    // ---- helpers ----

    /** Shorter arc between two longitudes, 0..180. */
    static double arc(double a, double b) {
        double d = norm(a - b);
        return d > 180 ? 360 - d : d;
    }

    static double norm(double d) {
        d %= 360;
        return d < 0 ? d + 360 : d;
    }
}
