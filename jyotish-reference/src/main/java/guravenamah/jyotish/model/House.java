package guravenamah.jyotish.model;

import java.util.List;

/**
 * What each house signifies, as Sanjay Rath uses it in his Tithi Pravesh lectures (confirmed/house-significations.md). A
 * house has several significations and none is singled out. Reference only: no rule reads this list. It is empty where the
 * lectures give nothing for the house itself.
 */
public enum House {
    FIRST(),
    SECOND("money", "food", "speech", "family"),
    THIRD(),
    FOURTH("mother and her protection", "home", "property"),
    FIFTH("meditation"),
    SIXTH("service, a job", "celibacy"),
    SEVENTH("marriage"),
    EIGHTH("transformation", "past karma, outside one's control", "other people's money"),
    NINTH("good fortune"),
    TENTH("vows and promises", "decisions"),
    ELEVENTH("the next life"),
    TWELFTH("renunciation");

    public static final Citation SOURCE = new Citation(Work.TITHI_PRAVESH_6, "Is 6th the house of service?", null, null,
            "confirmed/house-significations.md", "The other houses are from #5, #7 and #9 of the same series. The list is what he "
            + "mentions there, not all that a house signifies.");

    private final List<String> signifies;

    House(String... signifies) {
        this.signifies = List.of(signifies);
    }

    /** The house of a number, 1..12. */
    public static House of(int number) {
        if (number < 1 || number > 12) throw new IllegalArgumentException("house number 1..12: " + number);
        return values()[number - 1];
    }

    public int number() {
        return ordinal() + 1;
    }

    /** Separate significations, in no order of weight; empty where the lectures give none. */
    public List<String> signifies() {
        return signifies;
    }
}
