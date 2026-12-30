package guravenamah.jyotish.calc;

import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.pravesh.TithiPravesh;

/** Finds the yearly return of the birth tithi (confirmed/tithi-pravesh.md). */
public interface TithiPraveshCalculator {
    /** @param year 0 for the birth itself, 1 for the return near the first birthday, and so on */
    TithiPravesh pravesh(Chart birth, int year);

    /**
     * The last pravesh at or before a moment: its year runs until the next one.
     *
     * @param jd Julian day (UT), not before the birth
     */
    TithiPravesh runningAt(Chart birth, double jd);
}
