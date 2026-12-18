package guravenamah.jyotish.matching;

/** What a shared nadi does to a couple (confirmed/nadi-dosha.md). The name is the code to rely on, the text is for display. */
public enum NadiEffect {
    FINANCIAL_STRAIN("great financial strain"),
    CONSTANT_SHORTAGES("constant shortages"),
    ADJUSTMENT_PROBLEMS("serious adjustment problems"),
    NEED_FOR_SPACE("a constant need for space"),
    FEELS_COMPLETE_ALONE("each feels complete without the other"),
    WASTE("heavy waste"),
    WHIMSICAL_ATTITUDES("whimsical attitudes");

    private final String text;

    NadiEffect(String text) {
        this.text = text;
    }

    public String text() {
        return text;
    }
}
