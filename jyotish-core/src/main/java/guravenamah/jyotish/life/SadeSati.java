package guravenamah.jyotish.life;

import guravenamah.jyotish.model.Rashi;

import java.time.Instant;
import java.util.List;

/**
 * One Sade Sati: Saturn's passage through the 12th, 1st and 2nd signs from the birth Moon. Common practice [Commentary], not
 * yet one of the confirmed rules; it says when, not what it brings. Saturn turns back over a sign's border at times, so a
 * phase can come more than once, and there can be a gap when he steps out.
 *
 * @param start  when he first enters the 12th from the Moon
 * @param end    when he last leaves the 2nd
 * @param phases his stays, in order of time
 */
public record SadeSati(Instant start, Instant end, List<Phase> phases) {
    /** @param fromMoon 12, 1 or 2 */
    public record Phase(int fromMoon, Rashi sign, Instant start, Instant end) {
        public boolean overlaps(Instant from, Instant to) {
            return !start.isAfter(to) && end.isAfter(from);
        }
    }

    public SadeSati {
        phases = List.copyOf(phases);
    }
}
