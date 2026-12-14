package guravenamah.jyotish.model;

import java.util.Arrays;
import java.util.List;

/**
 * The 27 nakshatras counted in three groups of nine from a starting one (confirmed/navatara.md). The Moon's nakshatra
 * at birth gives the janma navatara and the lagna's the lagna navatara; which of the two to read is not decided here.
 * The lords repeat every nine too, so each planet rules exactly one tara. This only counts: it says nothing of what a
 * planet's tara brings.
 */
public record Navatara(Nakshatra start) {
    /** Counted from Ashwini. */
    public static final Navatara NATURAL = new Navatara(Nakshatra.ASHWINI);

    public Navatara {
        if (start == null) throw new IllegalArgumentException("the starting nakshatra is required");
    }

    public Tara taraOf(Nakshatra n) {
        return Tara.values()[stepsTo(n) % 9];
    }

    /** The tara a planet rules. */
    public Tara taraOf(Graha lord) {
        return Arrays.stream(Tara.values()).filter(t -> lordOf(t) == lord).findFirst().orElseThrow();
    }

    public Graha lordOf(Tara t) {
        return nakshatras(t).get(0).lord();
    }

    /** The group of nine, 1 to 3. */
    public int cycleOf(Nakshatra n) {
        return stepsTo(n) / 9 + 1;
    }

    /** The tara's three nakshatras, first cycle first. */
    public List<Nakshatra> nakshatras(Tara t) {
        Nakshatra[] all = Nakshatra.values();
        return List.of(0, 9, 18).stream().map(c -> all[(start.ordinal() + t.ordinal() + c) % 27]).toList();
    }

    private int stepsTo(Nakshatra n) {
        return Math.floorMod(n.ordinal() - start.ordinal(), 27);
    }
}
