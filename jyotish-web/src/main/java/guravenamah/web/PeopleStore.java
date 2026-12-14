package guravenamah.web;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * Saved birth details, by name, in one tab-separated file (PEOPLE_FILE). The file holds real people's birth data,
 * so it lives outside the repository: a Docker volume in the container, ~/.guravenamah otherwise. Names are
 * unique ignoring case; saving a name that exists replaces it. Each write goes to a temporary file (owner-only
 * permissions) that is then renamed over the old one, so a crash never leaves half a file.
 */
final class PeopleStore {
    static final String HEADER = "name\tdate\ttime\ttz\tlat\tlon";
    private static final Comparator<Person> ORDER =
            Comparator.comparing(Person::name, String.CASE_INSENSITIVE_ORDER).thenComparing(Person::name);

    /** One saved chart: the birth fields exactly as the endpoints take them. */
    record Person(String name, String date, String time, String tz, String lat, String lon) {
        Map<String, Object> json() {
            return HeatServer.ordered("name", name, "date", date, "time", time, "tz", tz, "lat", lat, "lon", lon);
        }

        private String line() {
            return String.join("\t", name, date, time, tz, lat, lon);
        }
    }

    private final Path file;

    PeopleStore(Path file) {
        this.file = file.toAbsolutePath();
    }

    Path file() {
        return file;
    }

    /** All saved charts, sorted by name; empty if nothing was saved yet. */
    synchronized List<Person> list() throws IOException {
        List<Person> out = new ArrayList<>();
        if (!Files.exists(file)) return out;
        for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            if (line.isBlank() || line.startsWith("#") || line.equals(HEADER)) continue;
            String[] f = line.split("\t", -1);
            if (f.length == 6) out.add(new Person(f[0], f[1], f[2], f[3], f[4], f[5]));
        }
        out.sort(ORDER);
        return out;
    }

    /** Adds the chart, or replaces the one with the same name (ignoring case). */
    synchronized void save(Person p) throws IOException {
        List<Person> all = list();
        all.removeIf(x -> x.name().equalsIgnoreCase(p.name()));
        all.add(p);
        write(all);
    }

    /** Removes the chart with this name (ignoring case); false if there was none. */
    synchronized boolean delete(String name) throws IOException {
        List<Person> all = list();
        if (!all.removeIf(x -> x.name().equalsIgnoreCase(name))) return false;
        write(all);
        return true;
    }

    private void write(List<Person> all) throws IOException {
        all.sort(ORDER);
        StringBuilder sb = new StringBuilder(HEADER).append('\n');
        for (Person p : all) sb.append(p.line()).append('\n');
        replace(file, sb);
    }

    /** Writes the whole file at once, readable only by its owner. */
    static void replace(Path file, CharSequence text) throws IOException {
        Path dir = file.getParent();
        Files.createDirectories(dir);
        Path tmp = Files.createTempFile(dir, ".saved-", ".tmp");
        try {
            Files.writeString(tmp, text, StandardCharsets.UTF_8);
            Files.move(tmp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(tmp);
        }
    }
}
