package guravenamah.jyotish.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.EnumSet;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NavataraTest {
    /** The book's table of the natural navatara, its names as printed there but for the accents. */
    @ParameterizedTest
    @CsvSource({
            "Janma,     Asvini,     Magha,            Mula,              Ketu",
            "Sampat,    Bharani,    Purva Phalguni,   Purvasadha,        Sukra",
            "Vipata,    Krttika,    Uttara Phalguni,  Uttarasadha,       Surya",
            "Ksema,     Rohini,     Hasta,            Sravana,           Candra",
            "Pratyari,  Mrgasira,   Citra,            Dhanistha,         Mangala",
            "Sadhaka,   Ardra,      Svati,            Satabhisaj,        Rahu",
            "Vadha,     Punarvasu,  Visakha,          Purva Bhadrapada,  Guru",
            "Mitra,     Pusya,      Anuradha,         Uttara Bhadrapada, Sani",
            "Atimitra,  Aslesa,     Jyestha,          Revati,            Budha"})
    void naturalNavatara(String tara, String first, String second, String third, String lord) {
        sameRow(Navatara.NATURAL, tara, List.of(nakshatra(first), nakshatra(second), nakshatra(third)), lord);
    }

    /** The book's worked example, where the lagna and the Moon are both in Purva Phalguni: numbers as printed. */
    @ParameterizedTest
    @CsvSource({
            "Janma,    11, 20,  2, Sukra",
            "Sampat,   12, 21,  3, Surya",
            "Vipata,   13, 22,  4, Candra",
            "Ksema,    14, 23,  5, Mangala",
            "Pratyari, 15, 24,  6, Rahu",
            "Sadhaka,  16, 25,  7, Guru",
            "Vadha,    17, 26,  8, Sani",
            "Mitra,    18, 27,  9, Budha",
            "Atimitra, 19,  1, 10, Ketu"})
    void countedFromPurvaPhalguni(String tara, int first, int second, int third, String lord) {
        Nakshatra[] all = Nakshatra.values();
        sameRow(new Navatara(Nakshatra.PURVA_PHALGUNI), tara, List.of(all[first - 1], all[second - 1], all[third - 1]), lord);
    }

    private static void sameRow(Navatara n, String tara, List<Nakshatra> row, String lord) {
        Tara t = Tara.find(tara).orElseThrow();
        assertEquals(row, n.nakshatras(t));
        assertEquals(Graha.find(lord).orElseThrow(), n.lordOf(t));
        assertEquals(t, n.taraOf(n.lordOf(t)));
        for (int i = 0; i < 3; i++) {
            assertEquals(t, n.taraOf(row.get(i)));
            assertEquals(i + 1, n.cycleOf(row.get(i)));
        }
    }

    /** The table prints Krittika without its i, and Mrigashira likewise; accents would carry it (ṛ). */
    private static Nakshatra nakshatra(String printed) {
        return Nakshatra.find(printed.replace("Krt", "Kṛt").replace("Mrg", "Mṛg").replace("Citra", "Chitra"))
                .orElseThrow(() -> new AssertionError(printed));
    }

    @ParameterizedTest
    @EnumSource(Nakshatra.class)
    void fromAnyStartEachPlanetRulesOneTara(Nakshatra start) {
        Navatara n = new Navatara(start);
        assertEquals(Tara.JANMA, n.taraOf(start));
        assertEquals(start.lord(), n.lordOf(Tara.JANMA));
        EnumSet<Graha> lords = EnumSet.noneOf(Graha.class);
        for (Tara t : Tara.values()) {
            lords.add(n.lordOf(t));
            assertEquals(t, n.taraOf(n.lordOf(t)));
            for (Nakshatra k : n.nakshatras(t)) assertEquals(n.lordOf(t), k.lord(), k + " shares its tara's lord");
        }
        assertEquals(EnumSet.allOf(Graha.class), lords);
    }

    @Test
    void names() {
        assertEquals(Optional.of(Tara.ATIMITRA), Tara.find("Parama Mitra"));
        assertEquals(Optional.of(Tara.VADHA), Tara.find("Naidhana"));
        assertEquals(Optional.of(Tara.KSHEMA), Tara.find("Kṣema"));
        assertEquals(Optional.empty(), Tara.find("Tara"));
        assertEquals(1, Tara.JANMA.number());
        assertEquals(9, Tara.ATIMITRA.number());
        assertThrows(IllegalArgumentException.class, () -> new Navatara(null));
    }
}
