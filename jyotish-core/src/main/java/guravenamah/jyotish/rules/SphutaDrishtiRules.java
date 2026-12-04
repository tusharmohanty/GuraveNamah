package guravenamah.jyotish.rules;

import guravenamah.jyotish.model.Graha;

/** Degree-based aspect value in virupas (BPHS ch. 26 vv. 6-12, Santhanam's rules 1-6 and special additions). */
public final class SphutaDrishtiRules {
    private SphutaDrishtiRules() {
    }

    /** @param d forward arc from the aspecting graha to the aspected point, 0..360 */
    public static double virupas(Graha from, double d) {
        double v;
        if (d < 30) v = 0;
        else if (d < 60) v = (d - 30) / 2;
        else if (d < 90) v = (d - 60) + 15;
        else if (d < 120) v = (120 - d) / 2 + 30;
        else if (d < 150) v = 150 - d;
        else if (d < 180) v = (d - 150) * 2;
        else if (d < 300) v = (300 - d) / 2;
        else v = 0;
        switch (from) {
            case MARS -> { if ((d >= 90 && d < 120) || (d >= 210 && d < 240)) v += 15; }
            case JUPITER -> { if ((d >= 120 && d < 150) || (d >= 240 && d < 270)) v += 30; }
            case SATURN -> { if ((d >= 60 && d < 90) || (d >= 270 && d < 300)) v += 45; }
            default -> { }
        }
        // A full aspect is 60. Saturn's +45 on 60-90° would otherwise exceed it. [CHECK] against Santhanam's
        // worked drik bala tables; capping is the common software reading.
        return Math.min(60, v);
    }
}
