package guravenamah.jyotish;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertFalse;

/** Reads the tables of the owner's confirmed rules in {@code confirmed/}, for the tests that hold the code to them. */
final class ConfirmedTables {
    private static final Path DIR = Path.of("..", "confirmed");

    private ConfirmedTables() {
    }

    /** The body rows of the first table in {@code file} whose header begins with {@code header}. */
    static List<List<String>> table(String file, String... header) throws IOException {
        List<List<String>> rows = new ArrayList<>();
        boolean inTable = false;
        for (String line : Files.readAllLines(DIR.resolve(file))) {
            String t = line.strip();
            if (!t.startsWith("|")) {
                if (inTable) break;
                continue;
            }
            List<String> cells = Arrays.stream(t.substring(1, t.length() - 1).split("\\|")).map(String::strip).toList();
            if (!inTable) {
                inTable = cells.size() >= header.length && cells.subList(0, header.length).equals(List.of(header));
            } else if (!cells.get(0).startsWith("---")) {
                rows.add(cells);
            }
        }
        assertFalse(rows.isEmpty(), file + ": no table headed " + List.of(header));
        return rows;
    }

    static <E extends Enum<E>> E named(Class<E> type, String name) {
        return Enum.valueOf(type, name.strip().toUpperCase(Locale.ROOT).replace(' ', '_'));
    }
}
