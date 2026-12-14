package guravenamah.jyotish.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;
import java.util.Optional;

import static guravenamah.jyotish.model.Nakshatra.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** The 27 nakshatras, their padas, and looking up names. The table itself is checked by ConfirmedNakshatrasTest. */
class NakshatraTest {

    @Test
    void lordsRepeatEveryNineAndNadisEverySix() {
        List<Graha> nine = lordsInOrder();
        assertEquals(List.of(Graha.KETU, Graha.VENUS, Graha.SUN, Graha.MOON, Graha.MARS, Graha.RAHU, Graha.JUPITER,
                Graha.SATURN, Graha.MERCURY), nine);
        List<Nadi> six = List.of(Nadi.ADYA, Nadi.MADHYA, Nadi.ANTYA, Nadi.ANTYA, Nadi.MADHYA, Nadi.ADYA);
        for (Nakshatra n : values()) {
            assertEquals(nine.get((n.number() - 1) % 9), n.lord(), n.name());
            assertEquals(six.get((n.number() - 1) % 6), n.nadi(), n.name());
        }
    }

    @Test
    void listsAreWorkedOut() {
        assertEquals(List.of(ASHWINI, MAGHA, MULA), ruledBy(Graha.KETU));
        assertEquals(List.of(BHARANI, PURVA_PHALGUNI, PURVA_ASHADHA), ruledBy(Graha.VENUS));
        assertEquals(List.of(3, 4, 9, 10, 15, 16, 21, 22, 27), in(Nadi.ANTYA).stream().map(Nakshatra::number).toList());
    }

    /** Every boundary, reached by each way of writing a position: 30° is Krittika 2, not Krittika 1. */
    @Test
    void aPadaBeginsExactlyOnItsBoundary() {
        for (int k = 0; k < 108; k++) {
            Pada want = new Pada(values()[k / 4], k % 4 + 1);
            int minutes = k * 200;                                  // 3°20' each
            Longitude typed = Longitude.of(Rashi.values()[minutes / 1800], minutes % 1800 / 60, minutes % 60, 0);
            assertEquals(want, typed.nakshatraPada(), "typed " + typed);
            assertEquals(want, new Longitude(want.start()).nakshatraPada(), "start of " + want);
            assertEquals(want, new Longitude(typed.degrees() + 3.33).nakshatraPada(), "end of " + want);
            Longitude before = new Longitude(typed.degrees() - 1 / 3600.0);      // one second earlier
            assertEquals(new Pada(values()[Math.floorMod(k - 1, 108) / 4], Math.floorMod(k - 1, 108) % 4 + 1),
                    before.nakshatraPada(), "before " + want);
        }
    }

    /** Dharma signs are fire, artha earth, kama air and moksha water. */
    @Test
    void aimAgreesWithTheNavamsaSign() {
        for (Nakshatra n : values()) {
            assertEquals(4, n.padas().size());
            for (Pada p : n.padas()) assertEquals(p.navamsa().element().ordinal(), p.aim().ordinal(), p.toString());
        }
        assertEquals(Purushartha.DHARMA, new Pada(ASHWINI, 1).aim());
        assertEquals(Purushartha.MOKSHA, new Pada(REVATI, 4).aim());
        assertThrows(IllegalArgumentException.class, () -> new Pada(ASHWINI, 5));
    }

    /** The owner's spellings, those on the lecture slides, and accented ones. */
    @ParameterizedTest
    @CsvSource({"Aswini,ASHWINI", "Ashvini,ASHWINI", "Aśvinī,ASHWINI", "Kritika,KRITTIKA", "Kṛttikā,KRITTIKA",
            "Mrigasira,MRIGASHIRA", "Mṛgaśira,MRIGASHIRA", "Poonarvasu,PUNARVASU", "pusya,PUSHYA", "Aslesha,ASHLESHA",
            "Purva Phalguni,PURVA_PHALGUNI", "Uttara phalguni,UTTARA_PHALGUNI", "Visakha,VISHAKHA", "Vishaka,VISHAKHA",
            "Jyestha,JYESHTHA", "Jyeṣṭhā,JYESHTHA", "Moola,MULA", "PurvaAsadha,PURVA_ASHADHA", "Purvashadh,PURVA_ASHADHA",
            "UttaraAsadha,UTTARA_ASHADHA", "Uttarashadh,UTTARA_ASHADHA", "Sravana,SHRAVANA", "Dhanistha,DHANISHTA",
            "Danistha,DHANISHTA", "Dhanishtha,DHANISHTA", "Satabisaj,SHATABHISHA", "Shatabisaj,SHATABHISHA",
            "Śatabhiṣaj,SHATABHISHA", "Satabhisha,SHATABHISHA", "Purva Bhadrapada,PURVA_BHADRAPADA",
            "Purvabhadra,PURVA_BHADRAPADA", "Uttara Badrapada,UTTARA_BHADRAPADA", "PURVA_ASHADHA,PURVA_ASHADHA"})
    void nakshatraNames(String written, Nakshatra expected) {
        assertEquals(Optional.of(expected), Nakshatra.find(written));
    }

    @ParameterizedTest
    @CsvSource({"Sukra,VENUS", "Śukra,VENUS", "Shukra,VENUS", "venus,VENUS", "Sun,SUN", "Surya,SUN", "Sūrya,SUN",
            "Chandra,MOON", "Candra,MOON", "Mangal,MARS", "Maṅgala,MARS", "Kuja,MARS", "Budha,MERCURY", "Guru,JUPITER",
            "Bṛhaspati,JUPITER", "Shani,SATURN", "Śani,SATURN", "Rahu,RAHU", "Rāhu,RAHU", "Ketu,KETU"})
    void grahaNames(String written, Graha expected) {
        assertEquals(Optional.of(expected), Graha.find(written));
    }

    @Test
    void everyNameFindsItsOwnConstantAndUnknownNamesFindNothing() {
        for (Nakshatra n : values()) assertEquals(Optional.of(n), Nakshatra.find(n.displayName()));
        for (Graha g : Graha.values()) {
            assertEquals(Optional.of(g), Graha.find(g.western()));
            assertEquals(Optional.of(g), Graha.find(g.sanskrit()));
        }
        for (String s : new String[]{"", "Purva", "Uttara", "Pluto", "Abhijit", null}) {
            assertEquals(Optional.empty(), Nakshatra.find(s));
            assertEquals(Optional.empty(), Graha.find(s));
        }
        // Two constants with one name cannot be loaded.
        assertThrows(IllegalStateException.class, () -> new Names<>(Nadi.values(), x -> List.of("same")));
    }
}
