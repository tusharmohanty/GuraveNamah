package guravenamah.jyotish.special;

import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Citation;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.Nakshatra;
import guravenamah.jyotish.model.SpecialNakshatra;
import guravenamah.jyotish.model.SpecialNakshatras;
import guravenamah.jyotish.model.Star;
import guravenamah.jyotish.model.Work;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * The special nakshatras of one chart, counted from one start: the canonical result, which services and pages only format
 * (confirmed/special-nakshatras.md). The significators are the planets in the star; if it is empty, its lord; and if that
 * lord is Rahu or Ketu, the planets in its sign as well. All who qualify are given, unranked.
 *
 * @param start  the nakshatra counted as 1
 * @param places one for each {@link SpecialNakshatra}, in order
 */
public record SpecialReading(Nakshatra start, List<Place> places) {
    public static final Citation SOURCE = new Citation(Work.BRIHAT_NAKSHATRA, "Special Nakshatra", "49–51, 113, 232–240", null,
            "confirmed/special-nakshatras.md", "The meanings are in our words. Where the book counts Naidhana and Karma both by 27 "
            + "and by 28, the 28 of its tables is used. The rule for the significators is drawn "
            + "from its readings, which do not always keep to it.");

    /**
     * @param houses         the house or, when the star lies in two signs, the two houses it is in, from the lagna
     * @param occupants      the planets in it
     * @param significators  who shows this side of life; never empty
     */
    public record Place(SpecialNakshatra special, Star star, List<Integer> houses, List<Graha> occupants, Basis basis,
                        List<Graha> significators) {
    }

    public static SpecialReading fromLagna(Chart c) {
        return of(c, c.lagnaSpecialNakshatras());
    }

    public static SpecialReading fromMoon(Chart c) {
        return of(c, c.janmaSpecialNakshatras());
    }

    private static SpecialReading of(Chart c, SpecialNakshatras count) {
        return new SpecialReading(count.start(), Arrays.stream(SpecialNakshatra.values()).map(s -> place(c, s, count.star(s))).toList());
    }

    private static Place place(Chart c, SpecialNakshatra s, Star star) {
        List<Integer> houses = star.rashis().stream().map(c::houseOf).toList();
        List<Graha> in = c.occupants(star);
        if (!in.isEmpty()) return new Place(s, star, houses, in, Basis.OCCUPANT, in);
        Graha lord = star.lord();
        List<Graha> lords = new ArrayList<>(List.of(lord));
        if (lord.isNode()) c.bhava(c.houseOf(lord)).occupants().stream().filter(g -> g != lord).forEach(lords::add);
        return new Place(s, star, houses, in, lords.size() == 1 ? Basis.LORD : Basis.NODE_LORD, List.copyOf(lords));
    }
}
