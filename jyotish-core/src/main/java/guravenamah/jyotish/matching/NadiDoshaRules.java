package guravenamah.jyotish.matching;

import guravenamah.jyotish.model.Nadi;

import java.util.List;

import static guravenamah.jyotish.matching.NadiEffect.*;

/**
 * What it does to a couple when both have their janma nakshatra in one nadi (Naga Nadi dosha): Sanjay Rath,
 * <i>Brihat Nakshatra</i>, "Nakshatra Mandala"; confirmed/nadi-dosha.md. Ask {@link NadiMatch} for the answer.
 */
final class NadiDoshaRules {
    private NadiDoshaRules() {
    }

    record Imbalance(Dominance dominance, List<NadiEffect> effects) {
    }

    static Imbalance shared(Nadi nadi) {
        return switch (nadi) {
            case ADYA -> new Imbalance(Dominance.HUSBAND, List.of(FINANCIAL_STRAIN, CONSTANT_SHORTAGES));
            case MADHYA -> new Imbalance(Dominance.CONTESTED, List.of(ADJUSTMENT_PROBLEMS, NEED_FOR_SPACE, FEELS_COMPLETE_ALONE));
            case ANTYA -> new Imbalance(Dominance.WIFE, List.of(WASTE, WHIMSICAL_ATTITUDES));
        };
    }
}
