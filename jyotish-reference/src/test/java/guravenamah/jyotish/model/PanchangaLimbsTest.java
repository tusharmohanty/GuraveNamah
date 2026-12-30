package guravenamah.jyotish.model;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PanchangaLimbsTest {
    /** The 60 half tithis from the new moon: one fixed, seven movable eight times, three fixed. */
    @Test
    void karanasOfAMonth() {
        List<Karana> month = new ArrayList<>();
        for (int i = 0; i < 60; i++) month.add(Karana.of(new Longitude(200), new Longitude((200 + 6 * i + 3) % 360)));
        assertEquals(Karana.KIMSTUGHNA, month.get(0));
        assertEquals(Karana.BAVA, month.get(1));
        assertEquals(Karana.VISHTI, month.get(7));
        assertEquals(Karana.BAVA, month.get(8));
        assertEquals(Karana.VISHTI, month.get(56));
        assertEquals(List.of(Karana.SHAKUNI, Karana.CHATUSHPADA, Karana.NAGA), month.subList(57, 60));
        for (int i = 0; i < 7; i++) assertEquals(8, Collections.frequency(month, Karana.values()[i]));
    }

    @Test
    void yogasFollowTheSum() {
        for (int i = 0; i < 27; i++) {
            double sum = (i + 0.5) * NityaYoga.SPAN;
            assertEquals(NityaYoga.values()[i], NityaYoga.of(new Longitude(300), new Longitude((sum + 60) % 360)));
            assertEquals(i + 1, NityaYoga.values()[i].number());
        }
    }
}
