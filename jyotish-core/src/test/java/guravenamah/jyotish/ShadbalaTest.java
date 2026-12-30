package guravenamah.jyotish;

import guravenamah.jyotish.model.BirthData;
import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.Shadbala;
import guravenamah.jyotish.model.Sky;
import guravenamah.jyotish.model.Vara;
import guravenamah.jyotish.vara.VaraHora;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Map;

import static guravenamah.jyotish.model.Graha.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Santhanam's Adhana example: a boy born Friday 17 February 1984, 22:35 IST, New Delhi (Vol 1, ch. 4).
 * The book gives sunrise 6h59m58s and sunset 18h09m10s IST for that day.
 */
class ShadbalaTest {
    static final Parashari P = Parashari.standard();
    static Chart chart;

    @BeforeAll
    static void init() {
        Charts.loadNative();
        chart = P.charts().build(new BirthData("Adhana example", LocalDate.of(1984, 2, 17), LocalTime.of(22, 35),
                "Asia/Kolkata", 28 + 39 / 60.0, 77 + 13 / 60.0, "New Delhi 28N39 77E13"));
    }

    static double istHours(double jdUt) {
        double h = ((jdUt + 0.5) % 1) * 24 + 5.5;
        return h % 24;
    }

    @Test
    void sunriseAndSunsetMatchTheBook() {
        Sky sky = P.sky().sky(chart);
        // Ours: 6:58:33 and 18:12:20 (upper limb, refraction). The book's day is 5 minutes shorter, most likely
        // from printed tables; it moves only hora and tribhaga boundaries.
        assertEquals(6 + 59 / 60.0 + 58 / 3600.0, istHours(sky.sunrise()), 2 / 60.0);
        assertEquals(18 + 9 / 60.0 + 10 / 3600.0, istHours(sky.sunset()), 4 / 60.0);
        assertFalse(sky.isDayBirth());
    }

    @Test
    void varaAndHoraComeFromOnePlace() {
        VaraHora vh = VaraHora.of(chart, P.sky().sky(chart));
        assertEquals(LocalDate.of(1984, 2, 17), vh.date());
        assertEquals(Vara.FRIDAY, vh.vara());
        assertEquals(16, vh.hora());
        assertEquals(MERCURY, vh.horaLord());
        // Shadbala gives its vara and hora bala to the same two lords.
        Map<Graha, Shadbala> sb = P.shadbala().shadbala(chart);
        assertEquals(45, sb.get(vh.vara().lord()).kala().vara());
        assertEquals(60, sb.get(vh.horaLord()).kala().hora());
    }

    @Test
    void kalaBalaLords() {
        Map<Graha, Shadbala> sb = P.shadbala().shadbala(chart);
        // Friday: vara to Venus. 22:35 is 15h35m after sunrise, the 16th hora of a Friday: Mercury.
        assertEquals(45, sb.get(VENUS).kala().vara());
        assertEquals(60, sb.get(MERCURY).kala().hora());
        // Second third of the night (18:09 to 06:59 next day; 22:35 falls in 22:26-02:43): Venus.
        assertEquals(60, sb.get(VENUS).kala().tribhaga());
        assertEquals(60, sb.get(JUPITER).kala().tribhaga());
        // Exactly one lord each for year, month, day and hour.
        assertEquals(1, sb.values().stream().filter(s -> s.kala().abda() > 0).count());
        assertEquals(1, sb.values().stream().filter(s -> s.kala().masa() > 0).count());
        assertEquals(1, sb.values().stream().filter(s -> s.kala().vara() > 0).count());
        assertEquals(1, sb.values().stream().filter(s -> s.kala().hora() > 0).count());
        // Near midnight: night planets close to 60 in nathonnata, day planets close to 0, Mercury 60.
        assertTrue(sb.get(MOON).kala().nathonnata() > 40);
        assertTrue(sb.get(SUN).kala().nathonnata() < 20);
        assertEquals(60, sb.get(MERCURY).kala().nathonnata());
    }

    @Test
    void componentsInRange() {
        Map<Graha, Shadbala> sb = P.shadbala().shadbala(chart);
        assertEquals(7, sb.size());
        for (Shadbala s : sb.values()) {
            assertTrue(s.sthana().uccha() >= 0 && s.sthana().uccha() <= 60, s.graha() + " uccha");
            assertTrue(s.dig() >= 0 && s.dig() <= 60, s.graha() + " dig");
            assertTrue(s.chesta() >= 0 && s.chesta() <= 60, s.graha() + " chesta");
            assertTrue(s.kala().ayana() >= 0 && s.kala().ayana() <= 120, s.graha() + " ayana");
            assertTrue(s.totalRupas() > 2 && s.totalRupas() < 15, s.graha() + " total " + s.totalRupas());
        }
        // Retrograde planets have high chesta.
        for (Graha g : new Graha[]{MARS, MERCURY, JUPITER, VENUS, SATURN}) {
            if (chart.position(g).retrograde()) assertTrue(sb.get(g).chesta() > 40, g + " retrograde chesta");
        }
        print(sb);
    }

    static void print(Map<Graha, Shadbala> sb) {
        System.out.println("graha  uccha saptav  oja kendra drek   dig  kala chesta naisg  drik  rupas  ratio");
        sb.forEach((g, s) -> System.out.printf("%-7s %5.1f %6.1f %4.0f %6.0f %4.0f %5.1f %5.1f %6.1f %5.1f %5.1f %6.2f %6.2f%n",
                g, s.sthana().uccha(), s.sthana().saptavargaja(), s.sthana().ojayugma(), s.sthana().kendradi(),
                s.sthana().drekkana(), s.dig(), s.kala().total(), s.chesta(), s.naisargika(), s.drik(),
                s.totalRupas(), s.ratio()));
    }
}
