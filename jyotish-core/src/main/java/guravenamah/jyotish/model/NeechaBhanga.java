package guravenamah.jyotish.model;

import java.util.Set;

/**
 * Cancellation of debilitation for one graha (rulebook "Neecha bhanga").
 * NB1-NB6 are the classical Phaladeepika 7.26-30 tests; NB7-NB9 are reported as separate flags.
 *
 * @param debilitated whether the graha is debilitated at all; the rest is empty if not
 * @param met         every rule that holds
 */
public record NeechaBhanga(Graha graha, boolean debilitated, Set<Rule> met) {
    public enum Rule {
        /** Dispositor in a kendra from lagna or Moon. */ NB1_DISPOSITOR_IN_KENDRA(true),
        /** Lord of the exaltation sign in a kendra from lagna or Moon. */ NB2_EXALTATION_LORD_IN_KENDRA(true),
        /** Planet exalted in the debilitation sign is in a kendra from lagna or Moon. */ NB3_EXALTED_PLANET_IN_KENDRA(true),
        /** Dispositor and exaltation lord in kendras from each other. */ NB4_LORDS_MUTUAL_KENDRA(true),
        /** Dispositor aspects the debilitated planet. */ NB5_DISPOSITOR_ASPECTS(true),
        /** Debilitated planet itself in a kendra from lagna or Moon. */ NB6_IN_KENDRA(true),
        /** Exalted in the navamsa. [CHECK] */ NB7_EXALTED_IN_NAVAMSA(false),
        /** Conjunct dispositor or exaltation lord, exchange with dispositor, or with an exalted planet. Modern. */
        NB8_ASSOCIATION(false),
        /** Retrograde (not Sun or Moon). Disputed. */ NB9_RETROGRADE(false);

        public final boolean classical;

        Rule(boolean classical) {
            this.classical = classical;
        }
    }

    /** True when at least one classical rule (NB1-NB6) holds. */
    public boolean cancelled() {
        return debilitated && met.stream().anyMatch(r -> r.classical);
    }
}
