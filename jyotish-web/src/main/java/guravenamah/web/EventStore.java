package guravenamah.web;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * The owner's own list of life events, events.tsv beside the saved charts: name, date, precision, event, primary and secondary
 * houses, tab-separated. Only read, never written: the owner edits it by hand. Real people's data, so it stays outside the
 * repository.
 */
final class EventStore {
    static final String HEADER = "name\tdate\tprecision\tevent\tprimary\tsecondary";

    /** How well the date is known. */
    enum Precision { DAY, MONTH, YEAR, /** the date only marks a longer or a future time */ ABOUT, /** no date: true of the whole life */ LIFELONG }

    /** @param houses the houses the owner reads it from, @param also the secondary ones */
    record Event(LocalDate date, Precision precision, String text, List<Integer> houses, List<Integer> also) {
        /** The start of the time it fell in, by the clock of {@code zone}; for {@link Precision#ABOUT} the noon of its date. */
        Instant from(ZoneId zone) {
            return switch (precision) {
                case DAY -> date.atStartOfDay(zone).toInstant();
                case MONTH -> date.withDayOfMonth(1).atStartOfDay(zone).toInstant();
                case YEAR -> date.withDayOfYear(1).atStartOfDay(zone).toInstant();
                default -> date.atTime(LocalTime.NOON).atZone(zone).toInstant();
            };
        }

        Instant to(ZoneId zone) {
            return switch (precision) {
                case DAY -> date.plusDays(1).atStartOfDay(zone).toInstant();
                case MONTH -> date.withDayOfMonth(1).plusMonths(1).atStartOfDay(zone).toInstant();
                case YEAR -> date.withDayOfYear(1).plusYears(1).atStartOfDay(zone).toInstant();
                default -> from(zone);
            };
        }
    }

    private final Path file;

    EventStore(Path file) {
        this.file = file.toAbsolutePath();
    }

    /** The events of one saved chart, in the order of the file; empty if there is no file or none for the name. */
    List<Event> of(String name) throws IOException {
        List<Event> out = new ArrayList<>();
        if (!Files.exists(file)) return out;
        int n = 0;
        for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            n++;
            if (line.isBlank() || line.startsWith("#") || line.equals(HEADER)) continue;
            String[] f = line.split("\t", -1);
            if (!f[0].strip().equalsIgnoreCase(name)) continue;
            try {
                boolean lifelong = f[1].equals("natal");
                out.add(new Event(lifelong ? null : LocalDate.parse(f[1]), lifelong ? Precision.LIFELONG : switch (f[2]) {
                    case "day" -> Precision.DAY;
                    case "month" -> Precision.MONTH;
                    case "year" -> Precision.YEAR;
                    default -> Precision.ABOUT;
                }, f[3], houses(f, 4), houses(f, 5)));
            } catch (RuntimeException e) {
                throw new IOException("events.tsv, line " + n + " cannot be read", e);
            }
        }
        return out;
    }

    private static List<Integer> houses(String[] f, int i) {
        return f.length <= i || f[i].isBlank() ? List.of() : Arrays.stream(f[i].split(",")).map(s -> Integer.parseInt(s.strip())).toList();
    }
}
