package guravenamah.jyotish.model;

import java.util.Optional;

/**
 * Nakshatra gandanta: the last two ghatikas of Revati, Ashlesha and Jyeshtha and the first two of Ashwini, Magha and
 * Mula, where a water sign ends and a fire sign begins. A ghatika is a sixtieth of a nakshatra, so each zone reaches
 * 26'40" either side of its junction (confirmed/gandanta.md).
 */
public enum Gandanta {
    /** Pisces into Aries. */
    REVATI_ASHWINI,
    /** Cancer into Leo. */
    ASHLESHA_MAGHA,
    /** Scorpio into Sagittarius. */
    JYESHTHA_MULA;

    /** A sixtieth of a nakshatra: 13'20". */
    public static final double GHATIKA = Nakshatra.SPAN / 60;

    /** How far the zone reaches on each side of the junction, in ghatikas. */
    public static final int GHATIKAS = 2;

    /** Ghatikas from one junction to the next: 120°. */
    private static final int APART = 540;

    /** In ghatikas: a position on an edge can divide out just short of it, as with padas. */
    private static final double ON_BOUNDARY = 1e-9;

    /** 0° Aries, Leo or Sagittarius. */
    public Longitude junction() {
        return new Longitude(ordinal() * APART * GHATIKA);
    }

    /** Revati–Ashwini. */
    public String displayName() {
        return ends().displayName() + "–" + begins().displayName();
    }

    /** The fire nakshatra that begins at the junction: Ashwini, Magha or Mula. */
    public Nakshatra begins() {
        return junction().nakshatra();
    }

    /** The water nakshatra that ends there: Revati, Ashlesha or Jyeshtha. */
    public Nakshatra ends() {
        Nakshatra[] all = Nakshatra.values();
        return all[(begins().ordinal() + all.length - 1) % all.length];
    }

    /** The zone a longitude falls in. It includes its start and leaves out its end, as a nakshatra does. */
    static Optional<Gandanta> at(double degrees) {
        int g = (int) Math.floor(degrees / GHATIKA + ON_BOUNDARY) % (3 * APART);
        int past = g % APART;
        if (past < GHATIKAS) return Optional.of(values()[g / APART]);
        if (past >= APART - GHATIKAS) return Optional.of(values()[(g / APART + 1) % 3]);
        return Optional.empty();
    }
}
