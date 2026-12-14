package guravenamah.jyotish.matching;

import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Citation;
import guravenamah.jyotish.model.Nakshatra;
import guravenamah.jyotish.model.Work;

import java.util.List;

/**
 * A couple compared by nadi: the canonical result, which services and pages only format (confirmed/nadi-dosha.md).
 * Everything follows from the two nakshatras, so a result cannot contradict itself.
 *
 * @param husband  the husband's janma nakshatra, the Moon's at birth; its nadi is {@link Nakshatra#nadi()}
 * @param wife     the wife's
 */
public record NadiMatch(Nakshatra husband, Nakshatra wife) {
    public static final Citation SOURCE = new Citation(Work.BRIHAT_NAKSHATRA, "Naga Nadi", "15", null,
            "confirmed/nadi-dosha.md", null);

    public static NadiMatch of(Chart husband, Chart wife) {
        return new NadiMatch(husband.janmaNakshatra(), wife.janmaNakshatra());
    }

    /** True when the two nadis differ. */
    public boolean balanced() {
        return husband.nadi() != wife.nadi();
    }

    /** Null when the couple is balanced. */
    public Dominance dominance() {
        return balanced() ? null : NadiDoshaRules.shared(husband.nadi()).dominance();
    }

    /** Empty when the couple is balanced. */
    public List<NadiEffect> effects() {
        return balanced() ? List.of() : NadiDoshaRules.shared(husband.nadi()).effects();
    }
}
