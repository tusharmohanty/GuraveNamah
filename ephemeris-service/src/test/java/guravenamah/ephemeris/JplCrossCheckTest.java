package guravenamah.ephemeris;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Raw tropical positions against NASA JPL Horizons (src/test/resources/jpl-horizons.csv).
 * Up to 2100 the difference must stay under 1.5 arc-seconds. Later dates depend on each side's
 * extrapolation of Delta T (Earth rotation), so they are only bounded loosely and reported.
 */
class JplCrossCheckTest {
    private static final String[] NAMES = {"Sun", "Moon", "Mercury", "Venus", "Mars", "Jupiter", "Saturn"};
    private static final int[] IDS = {SwissEph.SUN, SwissEph.MOON, SwissEph.MERCURY, SwissEph.VENUS,
            SwissEph.MARS, SwissEph.JUPITER, SwissEph.SATURN};

    @BeforeAll
    static void init() {
        Native.init();
    }

    @Test
    void tropicalLongitudesMatchHorizons() throws IOException {
        List<String> report = new ArrayList<>();
        report.add("| JD (UT) | " + String.join(" | ", NAMES) + " |");
        report.add("|---|---|---|---|---|---|---|---|");
        List<String> failures = new ArrayList<>();
        try (InputStream in = getClass().getResourceAsStream("/jpl-horizons.csv")) {
            String[] lines = new String(in.readAllBytes(), StandardCharsets.UTF_8).split("\n");
            for (String line : lines) {
                if (line.startsWith("#") || line.startsWith("jd_ut") || line.isBlank()) continue;
                String[] f = line.split(",", -1);
                double jd = Double.parseDouble(f[0]);
                boolean modern = jd < 2488069.5;   // 2100-01-01
                StringBuilder row = new StringBuilder("| " + f[0] + " |");
                for (int i = 0; i < NAMES.length; i++) {
                    if (f[i + 1].isBlank()) {
                        row.append(" n/a |");
                        continue;
                    }
                    double jpl = Double.parseDouble(f[i + 1]);
                    double swe = SwissEph.calcUt(jd, IDS[i], SwissEph.FLG_SWIEPH, 1)[0];
                    double arcsec = BookChartsTest.arcmin(swe, jpl) * 60;
                    row.append(String.format(" %+.2f\" |", arcsec));
                    double tol = modern ? 1.5 : 300;
                    if (Math.abs(arcsec) > tol) failures.add(NAMES[i] + " @" + f[0] + String.format(": %.2f\"", arcsec));
                }
                report.add(row.toString());
            }
        }
        Path out = Path.of("target/verification/jpl-horizons.md");
        Files.createDirectories(out.getParent());
        Files.writeString(out, String.join("\n", report) + "\n");
        assertTrue(failures.isEmpty(), failures.toString());
    }
}
