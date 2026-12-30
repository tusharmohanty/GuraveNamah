package guravenamah.jyotish.model;

import java.util.List;
import java.util.Map;

/**
 * Chara karakas under the project's blended scheme (rulebook "Chara karakas", Tushar's convention):
 * eight candidates (Sun to Saturn plus Rahu at 30° minus his degrees), eight BPHS roles, ties share a role
 * and merge Matru with Putra, and any role still empty falls back to its fixed karakas.
 *
 * @param ranking            candidates by effective degrees, highest first
 * @param effectiveDegrees   degrees used for the ranking (Rahu reversed)
 * @param karakas            each role's planet(s); more than one only on an exact tie, empty if vacant
 * @param matruPutraMerged   a tie occurred, so one planet is both Matru and Putra karaka
 * @param fixedFallback      for each vacant role, the fixed karakas to read instead (BPHS 32.13-21)
 * @param karakamsa          the navamsa sign of the Atmakaraka (ch. 33)
 */
public record CharaKarakas(List<Graha> ranking, Map<Graha, Double> effectiveDegrees,
                           Map<Role, List<Graha>> karakas, boolean matruPutraMerged,
                           Map<Role, List<Graha>> fixedFallback, Rashi karakamsa) {

    /** The eight BPHS roles in rank order. */
    public enum Role {
        ATMA, AMATYA, BHRATRU, MATRU, PITRU, PUTRA, GNATI, DARA;

        /** "Atmakaraka". */
        public String displayName() {
            return name().charAt(0) + name().substring(1).toLowerCase(java.util.Locale.ROOT) + "karaka";
        }
    }

    public Graha atmakaraka() {
        return karakas.get(Role.ATMA).get(0);
    }

    /** The single planet holding a role, or null if vacant or shared. */
    public Graha of(Role r) {
        List<Graha> g = karakas.get(r);
        return g.size() == 1 ? g.get(0) : null;
    }
}
