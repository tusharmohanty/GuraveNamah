package guravenamah.jyotish.pravesh;

import guravenamah.jyotish.model.Citation;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.Rashi;
import guravenamah.jyotish.model.Work;

/**
 * The lord of the weekday a tithi pravesh falls on, as it stands in the year chart (confirmed/tithi-pravesh.md): its sign
 * and house. The lords of that sign are in the {@link guravenamah.jyotish.house.HouseReading} of the house. It says where it is,
 * not what will happen.
 *
 * @param house where it sits, 1..12 from the year chart's lagna
 */
public record DayLord(Graha graha, Rashi sign, int house) {
    public static final Citation SOURCE = new Citation(Work.TITHI_PRAVESH_6, "the lord of the day insists that this must happen this year",
            null, null, "confirmed/tithi-pravesh.md", null);
}
