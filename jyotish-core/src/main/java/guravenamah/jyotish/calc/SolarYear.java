package guravenamah.jyotish.calc;

/**
 * The year dasha periods are counted in: the Sun's own (confirmed/dasha-year.md). One year has passed when the Sun is back
 * at the sidereal longitude it had at birth, half a year when it has gone 180° from there, and so on. The Sun is faster in
 * January than in July, so equal parts of a year are not equal numbers of days.
 */
public interface SolarYear {
    /**
     * The moment the Sun has moved {@code years} x 360° from where it was at {@code jd}.
     *
     * @param jd     Julian day (UT)
     * @param years  any number, with its fraction; negative for before {@code jd}
     * @return Julian day (UT)
     */
    double after(double jd, double years);
}
