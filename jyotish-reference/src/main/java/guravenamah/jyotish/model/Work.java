package guravenamah.jyotish.model;

/** The books and articles the confirmed rules are taken from. Each is named here once, and a {@link Citation} points at it. */
public enum Work {
    /** Page numbers are the printed ones of this edition. */
    BRIHAT_NAKSHATRA("Sanjay Rath", "Brihat Nakshatra", "ed. Chistabo, 2014"),
    /** Page numbers run on through the two volumes. */
    BPHS("Maharshi Parashara", "Brihat Parasara Hora Sastra", "tr. R. Santhanam, Ranjan Publications"),
    NAVAMSA_IN_ASTROLOGY("C.S. Patel", "Navamsa in Astrology", "Sagar Publications, 1997, reprinted 2001"),
    /** An article on the web: it has no pages. */
    TITHI_PRAVESHA("Sanjay Rath and P.V.R. Narasimha Rao", "Tithi Pravesha", "srath.com"),
    /** Quoted by his words: a video has no headings. */
    TITHI_PRAVESH_2("Sanjay Rath", "Tithi Pravesh #2", "video lecture, youtube.com/watch?v=2B327jVWz_k"),
    TITHI_PRAVESH_3("Sanjay Rath", "Tithi Pravesh #3", "video lecture, youtube.com/watch?v=4oCYFVroDkU"),
    TITHI_PRAVESH_5("Sanjay Rath", "Tithi Pravesh #5", "video lecture, youtube.com/watch?v=Vm9RJfMrqcY"),
    TITHI_PRAVESH_6("Sanjay Rath", "Tithi Pravesh #6", "video lecture, youtube.com/watch?v=aD226iH67bs");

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
