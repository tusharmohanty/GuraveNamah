package guravenamah.jyotish.model;

import java.util.List;
import java.util.Set;

/**
 * Yogas and special placements found in a chart. So far: the five Pancha Mahapurusha yogas (BPHS ch. 75)
 * and vargottama.
 *
 * @param mahapurusha      each Mars, Mercury, Jupiter, Venus or Saturn in its own or exaltation sign and in a
 *                         kendra from the lagna or from the Moon
 * @param vargottama       grahas whose navamsa sign is their rasi sign
 * @param lagnaVargottama  the lagna's navamsa sign is its rasi sign
 */
public record Yogas(List<Mahapurusha> mahapurusha, Set<Graha> vargottama, boolean lagnaVargottama) {

    public enum MahapurushaName {
        RUCHAKA(Graha.MARS), BHADRA(Graha.MERCURY), HAMSA(Graha.JUPITER), MALAVYA(Graha.VENUS), SASA(Graha.SATURN);

        public final Graha graha;

        MahapurushaName(Graha graha) {
            this.graha = graha;
        }

        public static MahapurushaName of(Graha g) {
            for (MahapurushaName n : values()) if (n.graha == g) return n;
            return null;
        }
    }

    /**
     * @param fromLagna  in a kendra from the lagna: the yoga as BPHS 75.1-2 defines it [Classical]
     * @param fromMoon   in a kendra from the Moon: Santhanam's note to 75.1-2 also counts this [VARIANT]
     * @param exalted    in its exaltation sign rather than its own sign
     */
    public record Mahapurusha(MahapurushaName name, Graha graha, int house, boolean exalted,
                              boolean fromLagna, boolean fromMoon) {
        /** Formed by the BPHS definition. */
        public boolean formed() {
            return fromLagna;
        }
    }

    /** Yogas formed by the BPHS definition (kendra from the lagna). */
    public List<Mahapurusha> formed() {
        return mahapurusha.stream().filter(Mahapurusha::formed).toList();
    }

    public boolean isVargottama(Graha g) {
        return vargottama.contains(g);
    }
}
