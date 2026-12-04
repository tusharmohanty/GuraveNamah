package guravenamah.jyotish.calc.impl;

import guravenamah.jyotish.calc.NaturalNatureCalculator;
import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Conventions;
import guravenamah.jyotish.model.Graha;

/**
 * BPHS 34.8-10 and ch. 3: Jupiter and Venus benefic; Sun, Mars, Saturn malefic; Rahu and Ketu malefic.
 * The Moon follows {@link Conventions#brightMoon()}. This only decides whether the Moon helps or harms what it
 * touches (aspects, kartari, Mercury's company, drik bala); the Moon's own strength from its phase is counted
 * once, in paksha bala. Mercury is benefic unless the grahas in its sign
 * include more malefics than benefics (rulebook: "benefic alone or with benefics; malefic with malefics";
 * a tie counts as benefic).
 */
public final class ParashariNaturalNatureCalculator implements NaturalNatureCalculator {
    private final Conventions conventions;

    public ParashariNaturalNatureCalculator(Conventions conventions) {
        this.conventions = conventions;
    }

    @Override
    public boolean isBenefic(Chart chart, Graha g) {
        return switch (g) {
            case JUPITER, VENUS -> true;
            case SUN, MARS, SATURN, RAHU, KETU -> false;
            case MOON -> brightMoon(chart);
            case MERCURY -> mercuryBenefic(chart);
        };
    }

    private boolean brightMoon(Chart chart) {
        double elong = chart.position(Graha.SUN).longitude().arcTo(chart.position(Graha.MOON).longitude());
        return switch (conventions.brightMoon()) {
            case SHUKLA_PAKSHA -> elong > 0 && elong < 180;
            case ASHTAMI_TO_ASHTAMI -> elong >= 90 && elong <= 270;
            case MORE_THAN_72_DEG_FROM_SUN -> Math.min(elong, 360 - elong) > 72;
        };
    }

    private boolean mercuryBenefic(Chart chart) {
        int good = 0, bad = 0;
        var sign = chart.position(Graha.MERCURY).rashi();
        for (Graha o : Graha.values()) {
            if (o == Graha.MERCURY || chart.position(o).rashi() != sign) continue;
            if (isBenefic(chart, o)) good++; else bad++;
        }
        return bad <= good;
    }
}
