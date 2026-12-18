package guravenamah.jyotish.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SpecialNakshatrasTest {

    /** Four starts from the source's tables, before and after Abhijit: the numbers of 28 printed for the ten places. */
    @ParameterizedTest
    @CsvSource({
            "ASHWINI,         4,  7, 10, 12, 16, 18, 19, 22, 25, 28",
            "KRITTIKA,        6,  9, 12, 14, 18, 20, 21, 24, 27,  2",
            "MRIGASHIRA,      8, 11, 14, 16, 20, 22, 23, 26,  1,  4",
            "ARDRA,           9, 12, 15, 17, 21, 23, 24, 27,  2,  5",
            "SHRAVANA,       26,  1,  4,  6, 10, 12, 13, 16, 19, 22"})
    void theTenPlaces(Nakshatra start, int jati, int naidhana, int karma, int desha, int sanghatika, int samudayika, int adhana,
                      int vainashika, int manasa, int abhisheka) {
        List<Star> printed = List.of(jati, naidhana, karma, desha, sanghatika, samudayika, adhana, vainashika, manasa, abhisheka)
                .stream().map(n -> Star.all().get(n - 1)).toList();
        List<Star> ours = Arrays.stream(SpecialNakshatra.values()).filter(SpecialNakshatra::withAbhijit)
                .map(new SpecialNakshatras(start)::star).toList();
        assertEquals(printed, ours);
    }

    /** The source's examples of the two counts: the father by 27, the guru by 28, from Rohini and from Mrigashira. */
    @Test
    void theFatherIsCountedWithoutAbhijit() {
        SpecialNakshatras rohini = new SpecialNakshatras(Nakshatra.ROHINI), mrigashira = new SpecialNakshatras(Nakshatra.MRIGASHIRA);
        assertEquals(Nakshatra.SHRAVANA, rohini.star(SpecialNakshatra.ADHANA_27));
        assertEquals(Abhijit.ABHIJIT, rohini.star(SpecialNakshatra.ADHANA));
        assertEquals(Nakshatra.DHANISHTA, mrigashira.star(SpecialNakshatra.ADHANA_27));
        assertEquals(Nakshatra.SHRAVANA, mrigashira.star(SpecialNakshatra.ADHANA));
    }

    /** The tables count Naidhana by 28, so it leaves the navatara's Vadha where the count passes Abhijit. */
    @ParameterizedTest
    @EnumSource(Nakshatra.class)
    void naidhanaAndTheFirstVadha(Nakshatra start) {
        boolean passesAbhijit = start.compareTo(Nakshatra.VISHAKHA) >= 0 && start.compareTo(Nakshatra.UTTARA_ASHADHA) <= 0;
        boolean same = new SpecialNakshatras(start).star(SpecialNakshatra.NAIDHANA) == new Navatara(start).nakshatras(Tara.VADHA).get(0);
        assertEquals(!passesAbhijit, same);
    }

    @ParameterizedTest
    @EnumSource(Nakshatra.class)
    void tenDifferentStarsFromAnyStart(Nakshatra start) {
        HashSet<Star> stars = new HashSet<>();
        for (SpecialNakshatra s : SpecialNakshatra.values()) if (s.withAbhijit()) stars.add(new SpecialNakshatras(start).star(s));
        assertEquals(10, stars.size());
        assertFalse(stars.contains(start), "the start is the 1st, which has no special name");
    }

    @Test
    void theTwentyEightStars() {
        List<Star> all = Star.all();
        assertEquals(28, all.size());
        assertEquals(Abhijit.ABHIJIT, all.get(21));
        assertEquals(Arrays.asList(Nakshatra.values()), all.stream().filter(s -> s != Abhijit.ABHIJIT).toList());
        assertEquals(Graha.SUN, Abhijit.ABHIJIT.lord());
        assertEquals("Abhijit", Abhijit.ABHIJIT.displayName());
        assertThrows(IllegalArgumentException.class, () -> new SpecialNakshatras(null));
    }

    /** Every star's signs are those of the positions it holds. */
    @Test
    void signs() {
        assertEquals(List.of(Rashi.ARIES, Rashi.TAURUS), Nakshatra.KRITTIKA.rashis());
        assertEquals(List.of(Rashi.CAPRICORN), Abhijit.ABHIJIT.rashis());
        for (Star s : Star.all()) {
            List<Rashi> held = IntStream.range(0, 720).mapToObj(i -> new Longitude(i / 2.0)).filter(s::holds)
                    .map(Longitude::rashi).distinct().toList();
            assertEquals(held, s.rashis(), s.displayName());
        }
    }

    /** 6°40' to 10°53'20" Capricorn. A position there is in the nakshatra under Abhijit as well. */
    @Test
    void abhijitLiesOverTwoNakshatras() {
        Star a = Abhijit.ABHIJIT;
        assertFalse(a.holds(Longitude.of(Rashi.CAPRICORN, 6, 39, 59)));
        assertTrue(a.holds(Longitude.of(Rashi.CAPRICORN, 6, 40, 0)));
        assertTrue(Nakshatra.UTTARA_ASHADHA.holds(Longitude.of(Rashi.CAPRICORN, 6, 40, 0)));
        assertTrue(a.holds(Longitude.of(Rashi.CAPRICORN, 10, 53, 19)));
        assertTrue(Nakshatra.SHRAVANA.holds(Longitude.of(Rashi.CAPRICORN, 10, 53, 19)));
        assertFalse(a.holds(Longitude.of(Rashi.CAPRICORN, 10, 53, 21)));
        for (int d = 0; d < 360; d++) {
            Longitude l = new Longitude(d);
            assertEquals(a.holds(l) ? 2 : 1, Star.all().stream().filter(s -> s.holds(l)).count(), "at " + d);
        }
    }
}
