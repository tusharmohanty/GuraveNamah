package guravenamah.jyotish.matching;

import guravenamah.jyotish.model.Nakshatra;
import guravenamah.jyotish.model.Navatara;
import guravenamah.jyotish.model.Tara;

/**
 * What one relative is to another, by the tara counted between their janma nakshatras (confirmed/relatives-tara.md). It has
 * a direction: what a wife is to her husband is not what he is to her.
 *
 * @param from     the janma nakshatra of the one the count starts at: whose relative the other is
 * @param to       the janma nakshatra of the relative who is described
 * @param ofChild  whether that relative is a child of the family, for whom the rule says more
 */
public record TaraRelation(Nakshatra from, Nakshatra to, boolean ofChild) {

    public Tara tara() {
        return new Navatara(from).taraOf(to);
    }

    public Manner manner() {
        return RelativesTaraRules.of(tara()).manner();
    }

    public Tone tone() {
        return RelativesTaraRules.of(tara()).tone();
    }

    /** Null unless the one described is a child of the family: then {@link Tara#meaning()} is all there is to say. */
    public ChildEffect childEffect() {
        return ofChild ? RelativesTaraRules.of(tara()).ofChild() : null;
    }
}
