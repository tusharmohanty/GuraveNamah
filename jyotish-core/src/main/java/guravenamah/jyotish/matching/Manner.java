package guravenamah.jyotish.matching;

/**
 * How one relative is to another, in a word or two (confirmed/relatives-tara.md). The name is the code to rely on, the
 * text is for display.
 */
public enum Manner {
    SUPPORTIVE_OR_DESTRUCTIVE("supportive, or very destructive"),
    BLESSING("a blessing"),
    STRUGGLING("struggling"),
    CARING("caring"),
    PUNISHING("punishing"),
    SERVING("serving"),
    EXPLOITING("exploiting"),
    LOVING("loving");

    private final String text;

    Manner(String text) {
        this.text = text;
    }

    public String text() {
        return text;
    }
}
