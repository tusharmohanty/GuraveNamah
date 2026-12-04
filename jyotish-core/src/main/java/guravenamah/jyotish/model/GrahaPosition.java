package guravenamah.jyotish.model;

/**
 * Where a graha is. Speed is degrees/day in longitude; negative means retrograde.
 * Rahu and Ketu (mean node) are always retrograde.
 */
public record GrahaPosition(Graha graha, Longitude longitude, double speed, double latitude) {
    public boolean retrograde() {
        return speed < 0;
    }

    public Rashi rashi() {
        return longitude.rashi();
    }
}
