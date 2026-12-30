package guravenamah.jyotish.pravesh;

import guravenamah.jyotish.Parashari;
import guravenamah.jyotish.house.HouseReading;
import guravenamah.jyotish.model.BirthData;
import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.Sky;
import guravenamah.jyotish.model.Tithi;
import guravenamah.jyotish.vara.VaraHora;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

/**
 * A tithi pravesh year: from one pravesh to the next, with the chart of the moment it began, cast for the birthplace. It
 * states what is in the chart; what that brings is not confirmed yet (confirmed/tithi-pravesh.md).
 *
 * @param previous the pravesh a year earlier; null in the first year, which begins at birth
 * @param tithi the birth tithi, which is also the one running at every pravesh
 * @param chart the year chart
 * @param day   the Vedic day and hora of the pravesh, with their lords; null near the poles, when no sunrise bounds the day
 * @param dayLord the lord of that weekday in the year chart; null when {@code day} is
 * @param ruler the ruler of the year; null when {@code day} is
 * @param houses the twelve houses of the year chart, each with its lords
 */
public record YearReading(Chart birth, TithiPravesh previous, TithiPravesh pravesh, TithiPravesh next, Tithi tithi, Chart chart, VaraHora day,
                          DayLord dayLord, Ruler ruler, List<HouseReading> houses) {

    /** The year running at a moment, which may not be before the birth. */
    public static YearReading at(Parashari p, Chart birth, Instant when) {
        TithiPravesh now = p.tithiPravesh().runningAt(birth, when.toEpochMilli() / 86_400_000.0 + 2440587.5);
        BirthData b = birth.birthData();
        LocalDateTime utc = LocalDateTime.ofInstant(now.at(), ZoneOffset.UTC);
        Chart chart = p.charts().build(new BirthData(b.name(), utc.toLocalDate(), utc.toLocalTime(), "UTC", b.latitude(),
                b.longitude(), b.place()));
        Sky sky = p.sky().sky(chart);
        boolean hasDay = sky.sunrise() <= sky.julianDayUt() && sky.julianDayUt() < sky.nextSunrise();
        VaraHora day = hasDay ? VaraHora.of(chart, sky) : null;
        return new YearReading(birth, now.year() == 0 ? null : p.tithiPravesh().pravesh(birth, now.year() - 1), now, p.tithiPravesh().pravesh(birth, now.year() + 1),
                Tithi.of(birth.position(Graha.SUN).longitude(), birth.position(Graha.MOON).longitude()), chart,
                day, day == null ? null : dayLord(chart, day.vara().lord()), day == null ? null : ruler(p, chart, day.horaLord()), HouseReading.all(p, chart));
    }

    private static DayLord dayLord(Chart chart, Graha g) {
        return new DayLord(g, chart.position(g).rashi(), chart.houseOf(g));
    }

    private static Ruler ruler(Parashari p, Chart chart, Graha g) {
        return new Ruler(g, chart.position(g), chart.houseOf(g), chart.housesOwnedBy(g), p.dignity().dignity(chart, g));
    }

    /** The house of the birth chart (1..12) in which the year chart's lagna rises. */
    public int lagnaInBirthChart() {
        return birth.houseOf(chart.lagnaRashi());
    }
}
