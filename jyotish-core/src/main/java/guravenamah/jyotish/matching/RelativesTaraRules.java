package guravenamah.jyotish.matching;

import guravenamah.jyotish.model.Tara;

/**
 * What each tara means between relatives: Sanjay Rath, <i>Brihat Nakshatra</i>, "Navatara relationships", pp. 42-43, after
 * Garga; confirmed/relatives-tara.md. Ask {@link TaraRelation} for the answer.
 */
final class RelativesTaraRules {
    private RelativesTaraRules() {
    }

    record Reading(Manner manner, Tone tone, ChildEffect ofChild) {
    }

    static Reading of(Tara tara) {
        return switch (tara) {
            case JANMA -> new Reading(Manner.SUPPORTIVE_OR_DESTRUCTIVE, Tone.MIXED, ChildEffect.FATAL_WITHOUT_REMEDY);
            case SAMPAT -> new Reading(Manner.BLESSING, Tone.SUPPORTIVE, ChildEffect.AUSPICIOUS);
            case VIPAT -> new Reading(Manner.STRUGGLING, Tone.DIFFICULT, ChildEffect.STRIFE);
            case KSHEMA -> new Reading(Manner.CARING, Tone.SUPPORTIVE, ChildEffect.GENTLE);
            case PRATYARI -> new Reading(Manner.PUNISHING, Tone.DIFFICULT, ChildEffect.INIMICAL);
            case SADHAKA -> new Reading(Manner.SERVING, Tone.SUPPORTIVE, ChildEffect.ACHIEVER);
            case VADHA -> new Reading(Manner.EXPLOITING, Tone.DIFFICULT, ChildEffect.MAY_STEAL);
            case MITRA -> new Reading(Manner.LOVING, Tone.SUPPORTIVE, ChildEffect.DUTIFUL);
            case ATIMITRA -> new Reading(Manner.BLESSING, Tone.SUPPORTIVE, ChildEffect.VERY_DEAR);
        };
    }
}
