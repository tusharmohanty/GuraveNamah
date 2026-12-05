package guravenamah.jyotish.model;

import java.time.Instant;

/** A sign ingress or a retrograde/direct station, timed to about a minute. */
public record TransitEvent(Instant when, Graha graha, Kind kind, Rashi sign, double degreeInSign) {
    public enum Kind { INGRESS, STATION_RETROGRADE, STATION_DIRECT }
}
