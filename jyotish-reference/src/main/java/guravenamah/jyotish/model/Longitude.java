package guravenamah.jyotish.model;

import java.util.Optional;

/** A sidereal ecliptic longitude, normalised to 0 (inclusive) .. 360 (exclusive) degrees. */
public record Longitude(double degrees) implements Comparable<Longitude> {
    public Longitude {
        degrees = degrees % 360.0;
        if (degrees < 0) degrees += 360.0;
    }

    public static Longitude of(Rashi rashi, double degreeInSign) {
        return new Longitude(rashi.ordinal() * 30.0 + degreeInSign);
    }

    public static Longitude of(Rashi rashi, int deg, int min, int sec) {
        return of(rashi, deg + min / 60.0 + sec / 3600.0);
    }

    public Rashi rashi() {
        return Rashi.values()[(int) (degrees / 30.0) % 12];
    }

    public double degreeInSign() {
        return degrees - rashi().ordinal() * 30.0;
    }

    public Nakshatra nakshatra() {
        return nakshatraPada().nakshatra();
    }

    /** 1..4. */
    public int pada() {
        return nakshatraPada().number();
    }

    /** The nakshatra and pada, with the pada's aim and navamsa sign. */
    public Pada nakshatraPada() {
        return Pada.at(degrees);
    }

    /** The gandanta this position falls in, if any (confirmed/gandanta.md). */
    public Optional<Gandanta> gandanta() {
        return Gandanta.at(degrees);
    }

    public Longitude plus(double deg) {
        return new Longitude(degrees + deg);
    }

    /** Forward arc from this longitude to {@code other}, 0..360. */
    public double arcTo(Longitude other) {
        return new Longitude(other.degrees - degrees).degrees;
    }

    @Override
    public int compareTo(Longitude o) {
        return Double.compare(degrees, o.degrees);
    }

    @Override
    public String toString() {
        long total = Math.round(degreeInSign() * 3600);
        return String.format("%s %d°%02d'%02d\"", rashi(), total / 3600, (total % 3600) / 60, total % 60);
    }
}
