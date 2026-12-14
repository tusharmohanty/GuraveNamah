package guravenamah.jyotish.model;

/** The books the confirmed rules are taken from. Each is named here once, and a {@link Citation} points at it. */
public enum Work {
    /** Page numbers are the printed ones of this edition. */
    BRIHAT_NAKSHATRA("Sanjay Rath", "Brihat Nakshatra", "ed. Chistabo, 2014");

    private final String author, title, edition;

    Work(String author, String title, String edition) {
        this.author = author;
        this.title = title;
        this.edition = edition;
    }

    public String author() {
        return author;
    }

    public String title() {
        return title;
    }

    /** The edition that page numbers refer to. */
    public String edition() {
        return edition;
    }
}
