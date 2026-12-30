package guravenamah.jyotish.pravesh;

import guravenamah.jyotish.model.Citation;
import guravenamah.jyotish.model.Dasa;
import guravenamah.jyotish.model.Longitude;
import guravenamah.jyotish.model.Work;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;

/**
 * The moment in a year when the Moon is again at its birth angle from the Sun, with the Sun in its birth sign
 * (confirmed/tithi-pravesh.md). The Sun can stay in a sign longer than the angle takes to return, so a year can have two
 * such moments; seldom, it has none. Then the one with the Sun closest to its birth degree is taken: that is the owner's
 * choice, not the source's.
 *
 * @param year   0 for the birth itself, 1 for the return near the first birthday, and so on
 * @param chosen the pravesh
 * @param others the returns in the birth sign that were passed over; empty in most years
 */
public record TithiPravesh(int year, Return chosen, Choice choice, List<Return> others) {
    public static final Citation SOURCE = new Citation(Work.TITHI_PRAVESHA, "Tithi Pravesha Chakra", null, null,
            "confirmed/tithi-pravesh.md", "Where a year has two such moments or none, taking the one with the Sun closest to its "
            + "birth degree is our choice, not the source's.");

    /** A moment when the birth angle is back, and where the Sun is then. @param jd Julian day (UT) */
    public record Return(double jd, Longitude sun) {
        public Instant at() {
            return Dasa.toInstant(jd);
        }
    }

    public TithiPravesh {
        others = List.copyOf(others);
    }

    /** Picks the pravesh from every return of the angle around the Sun's own return. */
    public static TithiPravesh choose(int year, Longitude birthSun, List<Return> returns) {
        List<Return> inSign = returns.stream().filter(r -> r.sun().rashi() == birthSun.rashi()).toList();
        Return chosen = (inSign.isEmpty() ? returns : inSign).stream()
                .min(Comparator.comparingDouble(r -> Math.abs(Math.IEEEremainder(r.sun().degrees() - birthSun.degrees(), 360))))
                .orElseThrow(() -> new IllegalArgumentException("no returns to choose from"));
        return new TithiPravesh(year, chosen, inSign.isEmpty() ? Choice.OUTSIDE : inSign.size() == 1 ? Choice.ONLY : Choice.CLOSER,
                inSign.stream().filter(r -> r != chosen).toList());
    }

    public double jd() {
        return chosen.jd();
    }

    public Instant at() {
        return chosen.at();
    }
}
