package guravenamah.jyotish.house;

import guravenamah.jyotish.Charts;
import guravenamah.jyotish.Parashari;
import guravenamah.jyotish.model.BirthData;
import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Dignity;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.Rashi;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/** Each house by its lord (confirmed/house-significations.md, rule 3), over 24 charts. */
class HouseReadingTest {
    /** The signs with a co-lord (confirmed/lordship.md). */
    static final Set<Rashi> CO_LORDS = EnumSet.of(Rashi.TAURUS, Rashi.VIRGO, Rashi.SCORPIO, Rashi.AQUARIUS);

    @Test
    void everyHouseHasItsLordsWhereTheySit() {
        Charts.loadNative();
        Parashari p = Parashari.standard();
        Set<Dignity> seen = EnumSet.noneOf(Dignity.class);
        for (int i = 0; i < 24; i++) {
            Chart c = p.charts().build(new BirthData(null, LocalDate.of(1985, 7, 5).plusDays(200L * i), LocalTime.of(i, 30), "Asia/Kolkata",
                    28.61, 77.21, null));
            List<HouseReading> houses = HouseReading.all(p, c);
            assertEquals(12, houses.size());
            for (int n = 1; n <= 12; n++) {
                HouseReading h = houses.get(n - 1);
                assertEquals(n, h.house());
                assertEquals((c.lagnaRashi().ordinal() + n - 1) % 12, h.sign().ordinal());
                assertEquals(h.sign().lords(), h.lords().stream().map(HouseReading.Lord::graha).toList());
                assertEquals(CO_LORDS.contains(h.sign()) ? 2 : 1, h.lords().size());
                for (HouseReading.Lord l : h.lords()) {
                    assertEquals(l.sign(), houses.get(l.house() - 1).sign());
                    assertEquals(c.position(l.graha()).rashi(), l.sign());
                    if (l.graha().isNode()) {
                        assertFalse(l.retrograde());
                        assertTrue(l.dignity() == null || EnumSet.of(Dignity.EXALTED, Dignity.MOOLATRIKONA, Dignity.OWN_SIGN, Dignity.DEBILITATED).contains(l.dignity()));
                    } else {
                        assertEquals(p.dignity().dignity(c, l.graha()), l.dignity());
                        seen.add(l.dignity());
                        if (l.house() == n) assertTrue(l.dignity().compareTo(Dignity.OWN_SIGN) <= 0, l + " is in its own house");
                    }
                }
            }
        }
        assertTrue(seen.size() >= 7, "the charts cover most dignities: " + seen);
    }
}
