package guravenamah.web;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CoordinatesTest {
    static final double MIN = 1e-9;
    static final double LAT = 28 + 37 / 60.0, LON = 77 + 13 / 60.0;   // New Delhi, 28°37'N 77°13'E

    @Test
    void decimal() {
        assertEquals(28.6167, Coordinates.latitude("28.6167"), MIN);
        assertEquals(28.6167, Coordinates.latitude(" +28.6167 "), MIN);
        assertEquals(-33.87, Coordinates.latitude("-33.87"), MIN);
        assertEquals(-33.87, Coordinates.latitude("33.87S"), MIN);
        assertEquals(-33.87, Coordinates.latitude("s 33.87"), MIN);
        assertEquals(-0.1278, Coordinates.longitude("0.1278W"), MIN);
        assertEquals(28.6167, Coordinates.latitude("28.6167°N"), MIN);
    }

    @Test
    void plainNumberIsAlwaysDecimal() {
        // The mix-up this class exists for: 28.37 is 28°22.2', not 28°37'
        assertEquals(28.37, Coordinates.latitude("28.37"), MIN);
        assertEquals(28.37, Coordinates.latitude("28.37N"), MIN);
    }

    @Test
    void degreesAndMinutes() {
        assertEquals(LAT, Coordinates.latitude("28°37'N"), MIN);
        assertEquals(LAT, Coordinates.latitude("28°37′N"), MIN);
        assertEquals(LAT, Coordinates.latitude("28º 37’ N"), MIN);     // iPad: º and a curly quote
        assertEquals(LAT, Coordinates.latitude("28 37 N"), MIN);
        assertEquals(LAT, Coordinates.latitude("N 28 37"), MIN);
        assertEquals(LAT, Coordinates.latitude("28:37"), MIN);
        assertEquals(LON, Coordinates.longitude("77°13′E"), MIN);
        assertEquals(LAT + 30 / 3600.0, Coordinates.latitude("28°37'30\"N"), MIN);
        assertEquals(LAT + 30 / 3600.0, Coordinates.latitude("28°37′30″N"), MIN);
        assertEquals(28 + 37.5 / 60, Coordinates.latitude("28°37.5'N"), MIN);
        assertEquals(-(118 + 15 / 60.0), Coordinates.longitude("118°15'W"), MIN);
        assertEquals(-(118 + 15 / 60.0), Coordinates.longitude("-118 15"), MIN);
    }

    @Test
    void atlasForm() {
        assertEquals(LAT, Coordinates.latitude("28N37"), MIN);
        assertEquals(LAT, Coordinates.latitude("28n37"), MIN);
        assertEquals(LON, Coordinates.longitude("77E13"), MIN);
        assertEquals(LAT + 30 / 3600.0, Coordinates.latitude("28n37'30"), MIN);
        assertEquals(-(51 + 30 / 60.0), Coordinates.latitude("51s30"), MIN);
    }

    @Test
    void refused() {
        for (String bad : new String[]{"", "abc", "28°37'X", "28 37 30 10", "28.5°37'", "28°60'", "28°37'60\"", "-28S", "28N37E",
                "91", "N"}) {
            assertThrows(IllegalArgumentException.class, () -> Coordinates.latitude(bad), bad);
        }
        assertThrows(IllegalArgumentException.class, () -> Coordinates.latitude("77E13"), "E is not a latitude");
        assertThrows(IllegalArgumentException.class, () -> Coordinates.longitude("28N37"), "N is not a longitude");
        assertThrows(IllegalArgumentException.class, () -> Coordinates.longitude("181"));
        assertEquals(180, Coordinates.longitude("180"), MIN);
    }
}
