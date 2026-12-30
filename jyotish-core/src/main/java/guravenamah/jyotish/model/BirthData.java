package guravenamah.jyotish.model;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZoneOffset;

/**
 * Birth (or event) data.
 *
 * @param timeZone IANA zone id (Asia/Kolkata), fixed offset (+05:30) or LMT
 * @param latitude north positive; @param longitude east positive
 */
public record BirthData(String name, LocalDate date, LocalTime time, String timeZone,
                        double latitude, double longitude, String place) {

    /** What a clock at the place of birth shows at another moment, by the same time zone. */
    public LocalDateTime clock(Instant when) {
        String tz = timeZone.strip();
        ZoneId zone = tz.equalsIgnoreCase("LMT") ? ZoneOffset.ofTotalSeconds((int) Math.round(longitude * 240)) : ZoneId.of(tz);
        return LocalDateTime.ofInstant(when, zone);
    }
}
