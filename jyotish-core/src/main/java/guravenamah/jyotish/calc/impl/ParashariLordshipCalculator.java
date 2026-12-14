package guravenamah.jyotish.calc.impl;

import guravenamah.jyotish.calc.LordshipCalculator;
import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.Lordship;
import guravenamah.jyotish.model.Lordship.FunctionalNature;
import guravenamah.jyotish.model.Lordship.Role;
import guravenamah.jyotish.rules.FunctionalNatureRules;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * Roles from the general rules of BPHS ch. 34 vv. 1-17; the verdict comes from the per-lagna verses
 * (vv. 19-44) where Parashara names the graha, otherwise from the general rules.
 */
public final class ParashariLordshipCalculator implements LordshipCalculator {

    @Override
    public Lordship lordship(Chart chart, Graha g) {
        List<Integer> houses = chart.housesOwnedBy(g);
        Set<Role> roles = EnumSet.noneOf(Role.class);
        boolean kendra = false, trikona = false;
        for (int h : houses) {
            switch (h) {
                case 1 -> roles.add(Role.LAGNA_LORD);
                case 4, 7, 10 -> { roles.add(Role.KENDRA_LORD); kendra = true; }
                case 5, 9 -> { roles.add(Role.TRIKONA_LORD); trikona = true; }
                case 3, 11 -> roles.add(Role.TRISHADAYA_LORD);
                case 6 -> { roles.add(Role.TRISHADAYA_LORD); roles.add(Role.DUSTHANA_LORD); }
                case 8 -> { roles.add(Role.EIGHTH_LORD); roles.add(Role.DUSTHANA_LORD); }
                case 12 -> { roles.add(Role.NEUTRAL_LORD); roles.add(Role.DUSTHANA_LORD); }
                case 2 -> roles.add(Role.NEUTRAL_LORD);
                default -> { }
            }
            if (h == 2 || h == 7) roles.add(Role.MARAKA);
        }
        if (kendra && trikona) roles.add(Role.YOGAKARAKA);

        FunctionalNature stated = FunctionalNatureRules.verdict(chart.lagnaRashi(), g);
        return new Lordship(g, houses, roles, stated != null ? stated : byGeneralRules(g, roles));
    }

    /** vv. 1-17, used only where the per-lagna verses are silent. */
    static FunctionalNature byGeneralRules(Graha g, Set<Role> r) {
        if (g.isNode()) return FunctionalNature.NEUTRAL;                       // v. 16: act by position
        if (r.contains(Role.YOGAKARAKA)) return FunctionalNature.BENEFIC;      // v. 14
        boolean good = r.contains(Role.TRIKONA_LORD) || r.contains(Role.LAGNA_LORD);
        boolean bad = r.contains(Role.TRISHADAYA_LORD)
                || (r.contains(Role.EIGHTH_LORD) && g != Graha.SUN && g != Graha.MOON);  // v. 6-7
        if (good && bad) return FunctionalNature.MIXED;
        if (good) return FunctionalNature.BENEFIC;
        if (bad) return FunctionalNature.MALEFIC;
        return FunctionalNature.NEUTRAL;   // kendra lords lose natural nature (vv. 2-7); 2nd/12th by association (v. 5)
    }
}
