package guravenamah.jyotish;

import guravenamah.jyotish.model.House;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static guravenamah.jyotish.ConfirmedTables.table;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** What the houses signify agrees with {@code confirmed/house-significations.md}. */
class ConfirmedHousesTest {
    @Test
    void whatEachHouseSignifies() throws IOException {
        var rows = table("house-significations.md", "House", "Signifies", "At");
        assertEquals(12, rows.size());
        for (int n = 1; n <= 12; n++) {
            assertEquals(n, Integer.parseInt(rows.get(n - 1).get(0)));
            String cell = rows.get(n - 1).get(1);
            assertEquals(cell.equals("—") ? List.of() : List.of(cell.split("; ")), House.of(n).signifies(), "house " + n);
            assertEquals(n, House.of(n).number());
        }
        assertThrows(IllegalArgumentException.class, () -> House.of(0));
        assertThrows(IllegalArgumentException.class, () -> House.of(13));
    }
}
