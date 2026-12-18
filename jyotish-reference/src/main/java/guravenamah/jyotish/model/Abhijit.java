package guravenamah.jyotish.model;

import java.util.List;

/**
 * The 28th star. It takes up no room of its own: it lies over the last pada of Uttara Ashadha and the first fifteenth of
 * Shravana, 6°40' to 10°53'20" Capricorn. Never a birth star (confirmed/special-nakshatras.md).
 */
public enum Abhijit implements Star {
    ABHIJIT;

    private static final Pada FIRST = new Pada(Nakshatra.UTTARA_ASHADHA, 4);

    @Override
    public String displayName() {
        return Names.display(this);
    }

    /** Uttara Ashadha's lord, as most of it lies there. */
    @Override
    public Graha lord() {
        return Nakshatra.UTTARA_ASHADHA.lord();
    }

    @Override
    public List<Rashi> rashis() {
        return List.of(FIRST.rashi());
    }

    @Override
    public boolean holds(Longitude l) {
        return l.nakshatraPada().equals(FIRST)
                || l.nakshatra() == Nakshatra.SHRAVANA && l.degrees() < Nakshatra.SHRAVANA.start() + Nakshatra.SPAN / 15;
    }
}
