package guravenamah.jyotish.pada;

import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Citation;
import guravenamah.jyotish.model.Gandanta;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.Longitude;
import guravenamah.jyotish.model.Pada;
import guravenamah.jyotish.model.Work;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

/**
 * Where the lagna and each graha fall among the 108 padas, and the marks a position can carry there: a vargottama
 * pada, a Pushkara navamsa and a gandanta zone. The canonical result, which services and pages only format
 * (confirmed/nakshatras.md, confirmed/gandanta.md).
 *
 * @param lagna  the lagna's
 * @param grahas each graha's, in the order of {@link Graha#values()}
 */
public record PadaReading(Point lagna, Map<Graha, Point> grahas) {
    public static final Citation VARGOTTAMA = new Citation(Work.NAVAMSA_IN_ASTROLOGY, "Vargottama Navamsa", "22–23",
            "Jataka Parijata 1.34", "confirmed/nakshatras.md", null);
    public static final Citation PUSHKARA = new Citation(Work.NAVAMSA_IN_ASTROLOGY, "Pushkara Navamsa", "31",
            "Vidyamadhaviyam Part I, pp. 30–31", "confirmed/nakshatras.md",
            "The verse Patel quotes names the fire, earth and air signs; the 1st and 3rd navamsas of the water signs are "
            + "in his own words.");
    public static final Citation GANDANTA = new Citation(Work.BPHS, "Remedies from Birth in Gandanta", "1026", null,
            "confirmed/gandanta.md", "The book gives two ghatikas either side. Reading a ghatika as a sixtieth of a nakshatra, "
            + "as Rath does (Brihat Nakshatra, p. 5), makes that 26'40\" of arc.");

    /**
     * @param pada       the nakshatra and pada
     * @param vargottama the pada's navamsa sign is the sign it lies in
     * @param pushkara   the pada is a Pushkara navamsa
     * @param gandanta   the zone it falls in, or null
     */
    public record Point(Pada pada, boolean vargottama, boolean pushkara, Gandanta gandanta) {
        static Point at(Longitude l) {
            Pada p = l.nakshatraPada();
            return new Point(p, p.vargottama(), p.pushkara(), l.gandanta().orElse(null));
        }
    }

    public PadaReading {
        Map<Graha, Point> copy = new EnumMap<>(Graha.class);
        copy.putAll(grahas);
        grahas = Collections.unmodifiableMap(copy);
    }

    public static PadaReading of(Chart c) {
        Map<Graha, Point> grahas = new EnumMap<>(Graha.class);
        c.positions().forEach((g, p) -> grahas.put(g, Point.at(p.longitude())));
        return new PadaReading(Point.at(c.lagna()), grahas);
    }
}
