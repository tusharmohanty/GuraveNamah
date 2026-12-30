package guravenamah.jyotish.model;

import java.time.DayOfWeek;
import java.time.LocalDate;

/**
 * The seven weekdays, Sunday first, each with the graha that rules it (confirmed/vara-hora.md). A Vedic day runs from
 * sunrise to the next sunrise and has 24 horas: the first is the day lord's, and each next one goes to the next graha in
 * {@link Graha#BY_SPEED}. The lord of the 25th, the first hora of the next day, rules that day, which is why the days
 * come in this order. Rahu and Ketu rule no day and no hora. Which day and hora a moment falls in needs its sunrise:
 * {@code vara.VaraHora} in {@code jyotish-core}.
 */
public enum Vara {
    SUNDAY("Ravivara", Graha.SUN, "ego: leave space for others"),
    MONDAY("Somavara", Graha.MOON, "beautiful, a white light"),
    TUESDAY("Mangalavara", Graha.MARS, "quick to fight: a red light, so brake"),
    WEDNESDAY("Budhavara", Graha.MERCURY, "always on the go, a green light"),
    THURSDAY("Guruvara", Graha.JUPITER, "good, the golden light of sunrise"),
    FRIDAY("Shukravara", Graha.VENUS, "romance, the light of sunset"),
    SATURDAY("Shanivara", Graha.SATURN, "problems may come up: a year to take care");

    /** The horas of a day. */
    public static final int HORAS = 24;

    /** For {@link #year()}. */
    public static final Citation YEAR_SOURCE = new Citation(Work.TITHI_PRAVESH_3, "it all depends on what day it is falling", null, null,
            "confirmed/tithi-pravesh.md", "Wednesday and Friday are from his #4. The weekday is only one part of his reading: its lord's "
            + "place in the year chart counts too.");

    private final String sanskrit;
    private final Graha lord;
    private final String year;

    Vara(String sanskrit, Graha lord, String year) {
        this.sanskrit = sanskrit;
        this.lord = lord;
        this.year = year;
    }

    /** "Friday". */
    public String displayName() {
        return Names.display(this);
    }

    /** "Shukravara". */
    public String sanskrit() {
        return sanskrit;
    }

    /** The graha that rules the day, and its first hora. */
    public Graha lord() {
        return lord;
    }

    /** What Rath says of a year whose Tithi Pravesh falls on this day (confirmed/tithi-pravesh.md). Reference only. */
    public String year() {
        return year;
    }

    public Vara next() {
        return values()[(ordinal() + 1) % values().length];
    }

    /** The lord of hora {@code n} of this day, 1 to 24, counted from its sunrise. */
    public Graha horaLord(int n) {
        if (n < 1 || n > HORAS) throw new IllegalArgumentException("hora " + n + ": a day has horas 1 to " + HORAS);
        return Graha.BY_SPEED.get((Graha.BY_SPEED.indexOf(lord) + n - 1) % Graha.BY_SPEED.size());
    }

    public DayOfWeek dayOfWeek() {
        return DayOfWeek.SUNDAY.plus(ordinal());
    }

    public static Vara of(DayOfWeek day) {
        return values()[day.getValue() % 7];
    }

    public static Vara of(LocalDate date) {
        return of(date.getDayOfWeek());
    }
}
