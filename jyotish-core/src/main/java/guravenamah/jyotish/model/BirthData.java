package guravenamah.jyotish.model;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Birth (or event) data.
 *
 * @param timeZone IANA zone id (Asia/Kolkata), fixed offset (+05:30) or LMT
 * @param latitude north positive; @param longitude east positive
 */
public record BirthData(String name, LocalDate date, LocalTime time, String timeZone,
                        double latitude, double longitude, String place) {
}
