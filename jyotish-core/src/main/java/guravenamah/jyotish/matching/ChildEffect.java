package guravenamah.jyotish.matching;

/**
 * What a child is to a parent, brother or sister (confirmed/relatives-tara.md). The name is the code to rely on, the text
 * is for display.
 */
public enum ChildEffect {
    FATAL_WITHOUT_REMEDY("said to be fatal to them unless the remedy is done, the eka nakshatra dosha puja"),
    AUSPICIOUS("brings blessings, always auspicious for them"),
    STRIFE("constant strife, little peace, many obstacles"),
    GENTLE("gentle and caring, tends to feel lonely; brings prosperity and well-being"),
    INIMICAL("the two are opposed to each other"),
    ACHIEVER("an achiever, and an able help to them"),
    MAY_STEAL("may steal from them and fall into addictions"),
    DUTIFUL("dutiful and friendly, removes obstacles, dear to them"),
    VERY_DEAR("very dear to them, brings fame and well-being to the family");

    private final String text;

    ChildEffect(String text) {
        this.text = text;
    }

    public String text() {
        return text;
    }
}
