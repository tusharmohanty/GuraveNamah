package guravenamah.ephemeris;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Birth data.
 *
 * @param timeZone   IANA zone id (e.g. Asia/Kolkata, applies historical offsets such as 1942-45 war time),
 *                   a fixed offset (+05:30), or LMT for local mean time from the longitude
 * @param latitude   degrees, north positive
 * @param longitude  degrees, east positive
 * @param houseSystem Swiss Ephemeris house system letter: W whole sign (default), P Placidus, S Sripati, ...
 */
public record ChartRequest(LocalDate date, LocalTime time, String timeZone, double latitude, double longitude,
                           Ayanamsa ayanamsa, boolean trueNode, char houseSystem) {
    public ChartRequest {
        if (latitude < -90 || latitude > 90) throw new IllegalArgumentException("latitude must be within -90..90");
        if (longitude < -180 || longitude > 180) throw new IllegalArgumentException("longitude must be within -180..180");
        if (ayanamsa == null) ayanamsa = Ayanamsa.LAHIRI;
        if (houseSystem == 0) houseSystem = 'W';
    }

    public static ChartRequest of(LocalDate date, LocalTime time, String tz, double lat, double lon) {
        return new ChartRequest(date, time, tz, lat, lon, Ayanamsa.LAHIRI, false, 'W');
    }
}
