package guravenamah.jyotish.matching;

import guravenamah.jyotish.matching.FamilyTaras.Member;
import guravenamah.jyotish.matching.FamilyTaras.Pair;
import guravenamah.jyotish.matching.FamilyTaras.Role;
import guravenamah.jyotish.model.Nakshatra;
import guravenamah.jyotish.model.Tara;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import static guravenamah.jyotish.model.Nakshatra.*;
import static org.junit.jupiter.api.Assertions.*;

class FamilyTarasTest {

    /** The ten counts worked out in the source, pp. 42-45. */
    @ParameterizedTest
    @CsvSource({
            "UTTARA_BHADRAPADA, ASHLESHA,          SAMPAT",
            "ASHLESHA,          UTTARA_BHADRAPADA, ATIMITRA",
            "ASHLESHA,          UTTARA_ASHADHA,    KSHEMA",
            "UTTARA_ASHADHA,    ASHLESHA,          VADHA",
            "UTTARA_ASHADHA,    PURVA_PHALGUNI,    ATIMITRA",
            "UTTARA_ASHADHA,    MAGHA,             MITRA",
            "UTTARA_ASHADHA,    ARDRA,             KSHEMA",
            "UTTARA_ASHADHA,    REVATI,            VADHA",
            "ARDRA,             JYESHTHA,          KSHEMA",
            "ARDRA,             ANURADHA,          VIPAT"})
    void rathsCounts(Nakshatra from, Nakshatra to, Tara tara) {
        assertEquals(tara, new TaraRelation(from, to, false).tara());
    }

    @Test
    void theTwoDirectionsPairUp() {
        Map<Tara, Tara> back = new EnumMap<>(Map.of(Tara.JANMA, Tara.JANMA, Tara.SAMPAT, Tara.ATIMITRA, Tara.ATIMITRA, Tara.SAMPAT,
                Tara.VIPAT, Tara.MITRA, Tara.MITRA, Tara.VIPAT, Tara.KSHEMA, Tara.VADHA, Tara.VADHA, Tara.KSHEMA,
                Tara.PRATYARI, Tara.SADHAKA, Tara.SADHAKA, Tara.PRATYARI));
        for (Nakshatra a : Nakshatra.values()) {
            for (Nakshatra b : Nakshatra.values()) {
                assertEquals(back.get(new TaraRelation(a, b, false).tara()), new TaraRelation(b, a, false).tara(), a + " and " + b);
            }
        }
    }

    @Test
    void aFamilyOfFourHasTwelveRelations() {
        List<Pair> pairs = new FamilyTaras(List.of(new Member(Role.HUSBAND, ASHLESHA), new Member(Role.WIFE, UTTARA_ASHADHA),
                new Member(Role.CHILD, PURVA_PHALGUNI), new Member(Role.CHILD, MAGHA))).pairs();
        assertEquals(12, pairs.size());
        assertEquals(12, new HashSet<>(pairs).size());
        assertEquals(List.of(1, 2, 3), pairs.stream().filter(p -> p.from() == 0).map(Pair::to).toList());

        TaraRelation wife = pairs.get(0).relation();
        assertEquals(Tara.KSHEMA, wife.tara());
        assertEquals(Manner.CARING, wife.manner());
        assertNull(wife.childEffect(), "Garga's list is of children");
        for (Pair p : pairs) assertEquals(p.to() >= 2, p.relation().childEffect() != null, p.toString());
    }

    /** Twins share a nakshatra and are still two people. */
    @Test
    void twins() {
        Member twin = new Member(Role.CHILD, ROHINI);
        List<Pair> pairs = new FamilyTaras(List.of(new Member(Role.WIFE, HASTA), twin, twin)).pairs();
        assertEquals(6, pairs.size());
        assertEquals(new Pair(1, 2, new TaraRelation(ROHINI, ROHINI, true)), pairs.get(3));
        assertEquals(ChildEffect.FATAL_WITHOUT_REMEDY, pairs.get(3).relation().childEffect());
        assertThrows(IllegalArgumentException.class, () -> new FamilyTaras(List.of(twin)));
    }
}
