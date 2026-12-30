package guravenamah.jyotish;

import guravenamah.jyotish.matching.FamilyTaras;
import guravenamah.jyotish.matching.NadiMatch;
import guravenamah.jyotish.model.Citation;
import guravenamah.jyotish.drishti.DrishtiReading;
import guravenamah.jyotish.model.House;
import guravenamah.jyotish.model.Offering;
import guravenamah.jyotish.model.Vara;
import guravenamah.jyotish.pada.PadaReading;
import guravenamah.jyotish.pravesh.DayLord;
import guravenamah.jyotish.pravesh.Ruler;
import guravenamah.jyotish.pravesh.TithiPravesh;
import guravenamah.jyotish.special.SpecialReading;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The source a canonical result cites is the one written down where its rule was confirmed. */
class ConfirmedSourcesTest {

    @Test
    void citationsAgreeWithTheConfirmedFiles() throws IOException {
        for (Citation c : List.of(NadiMatch.SOURCE, FamilyTaras.SOURCE, SpecialReading.SOURCE, PadaReading.VARGOTTAMA,
                PadaReading.PUSHKARA, PadaReading.GANDANTA, TithiPravesh.SOURCE,
                Ruler.SOURCE, Offering.SOURCE, Vara.YEAR_SOURCE, House.SOURCE, DayLord.SOURCE, DrishtiReading.RASHI_SOURCE)) {
            String file = Files.readString(Path.of("..").resolve(c.rule()));
            int from = file.indexOf("\n## Sources\n");
            assertTrue(from >= 0, c.rule() + " has no Sources");
            String sources = file.substring(from, file.indexOf("\n## ", from + 1)).replaceAll("\\s+", " ");
            for (String part : List.of(c.work().author(), c.work().title(), c.work().edition(), "\"" + c.section() + "\"", c.pages() == null ? "" : c.pages(),
                    c.after() == null ? "" : "after " + c.after())) {
                assertTrue(sources.contains(part), c.rule() + " does not name " + part);
            }
        }
    }

    @Test
    void inOneLine() {
        assertEquals("Sanjay Rath, Brihat Nakshatra (ed. Chistabo, 2014), \"Navatara relationships\", pp. 42–45, after Garga",
                FamilyTaras.SOURCE.text());
        assertEquals("Sanjay Rath, Brihat Nakshatra (ed. Chistabo, 2014), \"Naga Nadi\", p. 15", NadiMatch.SOURCE.text());
        assertEquals("Sanjay Rath, Brihat Nakshatra (ed. Chistabo, 2014), \"Special Nakshatra\", pp. 49–51, 113, 232–240",
                SpecialReading.SOURCE.text());
        assertEquals("C.S. Patel, Navamsa in Astrology (Sagar Publications, 1997, reprinted 2001), \"Vargottama Navamsa\", pp. 22–23, "
                + "after Jataka Parijata 1.34", PadaReading.VARGOTTAMA.text());
        assertEquals("C.S. Patel, Navamsa in Astrology (Sagar Publications, 1997, reprinted 2001), \"Pushkara Navamsa\", p. 31, "
                + "after Vidyamadhaviyam Part I, pp. 30–31", PadaReading.PUSHKARA.text());
        assertEquals("Maharshi Parashara, Brihat Parasara Hora Sastra (tr. R. Santhanam, Ranjan Publications), "
                + "\"Remedies from Birth in Gandanta\", p. 1026", PadaReading.GANDANTA.text());
        assertEquals("Sanjay Rath and P.V.R. Narasimha Rao, Tithi Pravesha (srath.com), \"Tithi Pravesha Chakra\"",
                TithiPravesh.SOURCE.text());
    }
}
