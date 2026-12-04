package guravenamah.jyotish.calc.impl;

import guravenamah.jyotish.calc.YogaCalculator;
import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Conventions;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.Rashi;
import guravenamah.jyotish.model.Varga;
import guravenamah.jyotish.model.Yogas;
import guravenamah.jyotish.model.Yogas.Mahapurusha;
import guravenamah.jyotish.model.Yogas.MahapurushaName;
import guravenamah.jyotish.rules.DignityRules;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

public final class ParashariYogaCalculator implements YogaCalculator {
    private final Conventions conventions;

    public ParashariYogaCalculator(Conventions conventions) {
        this.conventions = conventions;
    }

    @Override
    public Yogas yogas(Chart chart) {
        return new Yogas(mahapurusha(chart), vargottama(chart),
                ParashariVargaCalculator.sign(chart.lagna(), Varga.D9) == chart.lagnaRashi());
    }

    /**
     * BPHS 75.1-2: Mars, Mercury, Jupiter, Venus or Saturn in its own or exaltation sign, in a kendra to the lagna.
     * The test is by sign, so a moolatrikona sign counts as own. Kendra from the Moon is reported as a variant.
     */
    List<Mahapurusha> mahapurusha(Chart chart) {
        List<Mahapurusha> out = new ArrayList<>();
        Rashi moon = chart.position(Graha.MOON).rashi();
        for (MahapurushaName name : MahapurushaName.values()) {
            Graha g = name.graha;
            Rashi s = chart.position(g).rashi();
            boolean exalted = DignityRules.exaltation(g, conventions).sign() == s;
            if (!exalted && s.lord() != g) continue;
            int house = chart.houseOf(g);
            boolean fromLagna = isKendra(house);
            boolean fromMoon = isKendra(Math.floorMod(s.ordinal() - moon.ordinal(), 12) + 1);
            if (fromLagna || fromMoon) out.add(new Mahapurusha(name, g, house, exalted, fromLagna, fromMoon));
        }
        return List.copyOf(out);
    }

    /** Vargottama: the navamsa (D9) sign equals the rasi sign. */
    static Set<Graha> vargottama(Chart chart) {
        Set<Graha> out = EnumSet.noneOf(Graha.class);
        for (Graha g : Graha.values()) {
            var p = chart.position(g);
            if (p != null && ParashariVargaCalculator.sign(p.longitude(), Varga.D9) == p.rashi()) out.add(g);
        }
        return out;
    }

    static boolean isKendra(int house) {
        return house == 1 || house == 4 || house == 7 || house == 10;
    }
}
