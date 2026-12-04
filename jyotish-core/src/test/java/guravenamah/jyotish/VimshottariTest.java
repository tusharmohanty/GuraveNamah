package guravenamah.jyotish;

import guravenamah.jyotish.calc.impl.ParashariVimshottariCalculator;
import guravenamah.jyotish.model.BirthData;
import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Dasa;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.Nakshatra;
import guravenamah.jyotish.model.Vimshottari;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static guravenamah.jyotish.model.Graha.*;
import static org.junit.jupiter.api.Assertions.*;

class VimshottariTest {
    static final Parashari P = Parashari.standard();
    static Chart chart;

    @BeforeAll
    static void init() {
        Charts.loadNative();
        chart = P.charts().build(new BirthData("Pindayu example", LocalDate.of(1944, 5, 21), LocalTime.of(19, 1, 15),
                "Asia/Kolkata", 13 + 40 / 60.0, 79 + 20 / 60.0, "13N40 79E20"));
    }

    @Test
    void birthLordAndBalance() {
        Vimshottari v = P.vimshottari().vimshottari(chart, 1);
        Nakshatra n = chart.position(MOON).longitude().nakshatra();
        assertEquals(n.lord(), v.birthLord());
        double elapsed = (chart.position(MOON).longitude().degrees() - n.start()) / Nakshatra.SPAN;
        assertEquals(ParashariVimshottariCalculator.years(n.lord()) * (1 - elapsed), v.balanceYears(), 1e-9);
        // The first mahadasha ends exactly the balance after birth.
        Dasa first = v.mahadashas().get(0);
        assertEquals(chart.julianDayUt() + v.balanceYears() * 365.25, first.endJd(), 1e-6);
        assertTrue(first.startJd() <= chart.julianDayUt());
        assertEquals(List.of(first), v.runningAt(chart.julianDayUt()));
    }

    @Test
    void sequenceAndTotals() {
        Vimshottari v = P.vimshottari().vimshottari(chart, 3);
        assertEquals(9, v.mahadashas().size());
        double total = 0;
        for (int i = 0; i < 9; i++) {
            Dasa md = v.mahadashas().get(i);
            total += md.years();
            if (i > 0) assertEquals(v.mahadashas().get(i - 1).endJd(), md.startJd(), 1e-9);
            // Antardashas start with the mahadasha lord and fill it exactly.
            assertEquals(md.lord(), md.sub().get(0).lord());
            assertEquals(md.startJd(), md.sub().get(0).startJd(), 1e-9);
            assertEquals(md.endJd(), md.sub().get(8).endJd(), 1e-6);
            assertEquals(md.years(), md.sub().stream().mapToDouble(Dasa::years).sum(), 1e-9);
            for (Dasa ad : md.sub()) {
                assertEquals(9, ad.sub().size());
                assertEquals(ad.endJd(), ad.sub().get(8).endJd(), 1e-6);
                assertTrue(ad.sub().get(0).sub().isEmpty());
            }
        }
        assertEquals(120, total, 1e-9);
        // Order after Ketu: Venus, Sun, Moon, Mars, Rahu, Jupiter, Saturn, Mercury.
        List<Graha> order = v.mahadashas().stream().map(Dasa::lord).toList();
        List<Graha> cycle = List.of(KETU, VENUS, SUN, MOON, MARS, RAHU, JUPITER, SATURN, MERCURY);
        int start = cycle.indexOf(order.get(0));
        for (int i = 0; i < 9; i++) assertEquals(cycle.get((start + i) % 9), order.get(i));
    }

    @Test
    void antardashaLength() {
        // Venus-Sun bhukti: 20 x 6 / 120 = 1 year. Sun-Sun: 6 x 6 / 120 = 0.3 years.
        Vimshottari v = P.vimshottari().vimshottari(chart, 2);
        for (Dasa md : v.mahadashas()) {
            for (Dasa ad : md.sub()) {
                double expected = ParashariVimshottariCalculator.years(md.lord())
                        * ParashariVimshottariCalculator.years(ad.lord()) / 120;
                assertEquals(expected, ad.years(), 1e-12);
                assertEquals(List.of(md.lord(), ad.lord()), ad.lords());
            }
        }
    }
}
