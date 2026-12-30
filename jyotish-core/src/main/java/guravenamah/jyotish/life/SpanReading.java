package guravenamah.jyotish.life;

import guravenamah.jyotish.activation.NatalReading;
import guravenamah.jyotish.calc.TransitCalculator;
import guravenamah.jyotish.model.Dasa;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.Transit;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Set;

/**
 * What ran during a stretch of a life: a day, a month or a year. It states the periods and the slow planets; it does not say
 * that any of them brought what happened then.
 *
 * @param antardashas      every one that ran in it, in order
 * @param pratyantardashas the same, one level down; empty for a stretch too long for them to say anything
 * @param slow             the slow planets at the middle of it, against the birth chart
 * @param sadeSati         Saturn's phases in it, if any
 */
public record SpanReading(List<Dasa> antardashas, List<Dasa> pratyantardashas, List<Transit> slow, List<SadeSati.Phase> sadeSati) {
    /** They stay a year or more in a sign. */
    static final Set<Graha> SLOW = Set.of(Graha.JUPITER, Graha.SATURN, Graha.RAHU, Graha.KETU);
    /** The longest stretch read down to the pratyantardasha: a month. */
    static final Duration FINE = Duration.ofDays(31);

    public static SpanReading of(NatalReading nr, TransitCalculator transits, List<SadeSati> sadeSatis, Instant from, Instant to) {
        if (to.isBefore(from)) throw new IllegalArgumentException("the stretch ends before it starts");
        if (to.isBefore(nr.birth())) throw new IllegalArgumentException("the stretch is before the birth");
        List<Dasa> ad = nr.dasha().mahadashas().stream().flatMap(d -> d.sub().stream()).filter(d -> runs(d, from, to)).toList();
        List<Dasa> pd = Duration.between(from, to).compareTo(FINE) > 0 ? List.of()
                : ad.stream().flatMap(d -> d.sub().stream()).filter(d -> runs(d, from, to)).toList();
        Instant middle = from.plus(Duration.between(from, to).dividedBy(2));
        return new SpanReading(ad, pd, transits.transits(nr.chart(), middle).stream().filter(t -> SLOW.contains(t.graha())).toList(),
                sadeSatis.stream().flatMap(s -> s.phases().stream()).filter(p -> p.overlaps(from, to)).toList());
    }

    private static boolean runs(Dasa d, Instant from, Instant to) {
        return !d.start().isAfter(to) && d.end().isAfter(from);
    }
}
