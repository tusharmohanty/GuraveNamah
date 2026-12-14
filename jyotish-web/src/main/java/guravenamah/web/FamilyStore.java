package guravenamah.web;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;

/**
 * Saved families, in families.tsv beside the saved charts: one line per member, with the role and the name of a saved
 * chart. Birth details stay in {@link PeopleStore} alone. Family names are unique ignoring case; children keep the order
 * they were given in.
 */
final class FamilyStore {
    static final String HEADER = "family\trole\tperson";
    private static final String HUSBAND = "husband", WIFE = "wife", CHILD = "child";

    /** @param husband the name of a saved chart, or null; so too the wife */
    record Family(String name, String husband, String wife, List<String> children) {
        Family {
            children = List.copyOf(children);
        }

        List<String> members() {
            return Stream.concat(Stream.of(husband, wife).filter(Objects::nonNull), children.stream()).toList();
        }

        boolean has(String person) {
            return members().stream().anyMatch(person::equalsIgnoreCase);
        }

        Map<String, Object> json() {
            return HeatServer.ordered("name", name, "husband", husband, "wife", wife, "children", children);
        }
    }

    private final Path file;

    FamilyStore(Path file) {
        this.file = file.toAbsolutePath();
    }

    /** All saved families, sorted by name; empty if nothing was saved yet. */
    synchronized List<Family> list() throws IOException {
        if (!Files.exists(file)) return List.of();
        Map<String, List<String[]>> lines = new LinkedHashMap<>();
        for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            if (line.isBlank() || line.startsWith("#") || line.equals(HEADER)) continue;
            String[] f = line.split("\t", -1);
            if (f.length == 3) lines.computeIfAbsent(f[0], k -> new ArrayList<>()).add(f);
        }
        List<Family> out = new ArrayList<>();
        lines.forEach((name, rows) -> out.add(new Family(name, only(rows, HUSBAND), only(rows, WIFE),
                rows.stream().filter(r -> r[1].equals(CHILD)).map(r -> r[2]).toList())));
        out.sort(Comparator.comparing(Family::name, String.CASE_INSENSITIVE_ORDER));
        return out;
    }

    /** Adds the family, or replaces the one with the same name (ignoring case). */
    synchronized void save(Family f) throws IOException {
        List<Family> all = new ArrayList<>(list());
        all.removeIf(x -> x.name().equalsIgnoreCase(f.name()));
        all.add(f);
        write(all);
    }

    /** Removes the family with this name (ignoring case); false if there was none. Its members' charts stay. */
    synchronized boolean delete(String name) throws IOException {
        List<Family> all = new ArrayList<>(list());
        if (!all.removeIf(x -> x.name().equalsIgnoreCase(name))) return false;
        write(all);
        return true;
    }

    private void write(List<Family> all) throws IOException {
        StringBuilder sb = new StringBuilder(HEADER).append('\n');
        for (Family f : all) {
            line(sb, f, HUSBAND, f.husband());
            line(sb, f, WIFE, f.wife());
            for (String c : f.children()) line(sb, f, CHILD, c);
        }
        PeopleStore.replace(file, sb);
    }

    private static void line(StringBuilder sb, Family f, String role, String person) {
        if (person != null) sb.append(String.join("\t", f.name(), role, person)).append('\n');
    }

    private static String only(List<String[]> rows, String role) {
        return rows.stream().filter(r -> r[1].equals(role)).map(r -> r[2]).findFirst().orElse(null);
    }
}
