package guravenamah.jyotish.vara;

import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.Karana;
import guravenamah.jyotish.model.Longitude;
import guravenamah.jyotish.model.Nakshatra;
import guravenamah.jyotish.model.NityaYoga;
import guravenamah.jyotish.model.Sky;
import guravenamah.jyotish.model.Tithi;

/**
 * The five limbs of a chart's moment. The usual definitions [Commentary]; only the vara, the tithi and the nakshatra are among
 * the confirmed rules so far.
 *
 * @param day the weekday, from sunrise, with its hora; null near the poles, when no sunrise bounds the day
 */
public record Panchanga(VaraHora day, Tithi tithi, Nakshatra nakshatra, NityaYoga yoga, Karana karana) {
    public static Panchanga of(Chart chart, Sky sky) {
        Longitude sun = chart.position(Graha.SUN).longitude(), moon = chart.position(Graha.MOON).longitude();
        boolean hasDay = sky.sunrise() <= sky.julianDayUt() && sky.julianDayUt() < sky.nextSunrise();
        return new Panchanga(hasDay ? VaraHora.of(chart, sky) : null, Tithi.of(sun, moon), chart.janmaNakshatra(), NityaYoga.of(sun, moon),
                Karana.of(sun, moon));
    }
}
