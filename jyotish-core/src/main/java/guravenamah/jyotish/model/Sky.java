package guravenamah.jyotish.model;

import java.util.Map;

/**
 * Astronomical facts about the moment of a chart that the D1 positions do not carry.
 * All times are Julian days (UT). The Vedic day runs from {@code sunrise} to {@code nextSunrise}.
 *
 * @param declinations   true declination of each of the seven grahas, degrees, north positive
 * @param meanLongitudes tropical mean longitudes for chesta bala: key SUN is the mean Sun, others the
 *                       heliocentric mean longitude of the planet
 * @param tropicalLongitudes true geocentric tropical longitudes (chesta kendra is frame-sensitive)
 */
public record Sky(double julianDayUt, double sunrise, double sunset, double nextSunrise, double localNoon,
                  Map<Graha, Double> declinations, Map<Graha, Double> meanLongitudes,
                  Map<Graha, Double> tropicalLongitudes) {

    public boolean isDayBirth() {
        return julianDayUt < sunset;
    }
}
