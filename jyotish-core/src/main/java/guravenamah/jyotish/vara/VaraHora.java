package guravenamah.jyotish.vara;

import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.Sky;
import guravenamah.jyotish.model.Vara;

import java.time.LocalDate;
import java.time.temporal.JulianFields;
import java.util.Objects;

/**
 * The Vedic day and hora of a chart's moment (confirmed/vara-hora.md). The day runs from sunrise to the next sunrise and
 * is the weekday of the date its sunrise falls on, so a birth after midnight but before sunrise belongs to the day before.
 * Its 24 horas divide the span from sunrise to the next sunrise into equal parts: they follow the sunrise, not the clock.
 * The lords of the day and of each hora: {@link Vara}.
 *
 * @param date the civil date of the sunrise that began the day, in local mean time
 * @param hora 1 to 24, counted from that sunrise
 */
public record VaraHora(LocalDate date, int hora) {
    public VaraHora {
        Objects.requireNonNull(date, "date");
        if (hora < 1 || hora > Vara.HORAS) throw new IllegalArgumentException("hora " + hora + ": a day has horas 1 to " + Vara.HORAS);
    }

    /** The day and hora of a timed chart, from the sunrises of its {@link Sky}. */
    public static VaraHora of(Chart chart, Sky sky) {
        if (chart.birthData() == null) throw new IllegalArgumentException("the vara needs the place of birth: build the chart from birth data");
        return at(sky.julianDayUt(), sky.sunrise(), sky.nextSunrise(), chart.birthData().longitude());
    }

    /**
     * @param jdUt        the moment, as a Julian day (UT)
     * @param sunrise     the sunrise that began its day, at or before it
     * @param nextSunrise the sunrise after it
     * @param longitude   of the place, east positive: it gives the local date of the sunrise
     */
    public static VaraHora at(double jdUt, double sunrise, double nextSunrise, double longitude) {
        if (!(sunrise <= jdUt && jdUt < nextSunrise)) {
            throw new IllegalArgumentException("the moment must fall from one sunrise to the next");
        }
        long dayNumber = (long) Math.floor(sunrise + longitude / 360.0 + 0.5);
        LocalDate date = LocalDate.EPOCH.with(JulianFields.JULIAN_DAY, dayNumber);
        double part = Vara.HORAS * (jdUt - sunrise) / (nextSunrise - sunrise);
        return new VaraHora(date, 1 + (int) Math.min(Vara.HORAS - 1, Math.floor(part)));
    }

    public Vara vara() {
        return Vara.of(date);
    }

    public Graha horaLord() {
        return vara().horaLord(hora);
    }
}
