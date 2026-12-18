package guravenamah.jyotish.model;

/** The books the confirmed rules are taken from. Each is named here once, and a {@link Citation} points at it. */
public enum Work {
    /** Page numbers are the printed ones of this edition. */
    BRIHAT_NAKSHATRA("Sanjay Rath", "Brihat Nakshatra", "ed. Chistabo, 2014"),
    /** Page numbers run on through the two volumes. */
    BPHS("Maharshi Parashara", "Brihat Parasara Hora Sastra", "tr. R. Santhanam, Ranjan Publications"),
    NAVAMSA_IN_ASTROLOGY("C.S. Patel", "Navamsa in Astrology", "Sagar Publications, 1997, reprinted 2001");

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
