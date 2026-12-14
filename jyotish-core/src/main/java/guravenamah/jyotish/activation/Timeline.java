package guravenamah.jyotish.activation;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

/**
 * A life in months from birth, each read at its middle.
 *
 * @param houses  one entry per month: houses 1..12, without reasons
 */
public record Timeline(Instant birth, List<List<HouseHeat>> houses) {
    /** A twelfth of a Julian year: an even column. The dasha periods have their own year, the Sun's. */
    public static final Duration MONTH = Duration.ofSeconds((long) (365.25 * 86400 / 12));

    /** The moment that stands for month {@code m}, 0 being the month that begins at birth. */
    static Instant middleOf(Instant birth, int m) {
        return birth.plus(MONTH.multipliedBy(m)).plus(MONTH.dividedBy(2));
    }
}
