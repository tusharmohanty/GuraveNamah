package guravenamah.jyotish.rules;

import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.Relationship.Natural;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

import static guravenamah.jyotish.model.Graha.*;

/**
 * Natural friendship, BPHS ch. 3 v. 55 (verified in the rulebook). Not always mutual.
 * Rahu and Ketu are not in BPHS; the common later convention treats Rahu like Saturn and Ketu like Mars.
 */
public final class FriendshipRules {
    private static final Map<Graha, Set<Graha>> FRIENDS = new EnumMap<>(Graha.class);
    private static final Map<Graha, Set<Graha>> ENEMIES = new EnumMap<>(Graha.class);

    static {
        put(SUN, EnumSet.of(MOON, MARS, JUPITER), EnumSet.of(VENUS, SATURN));
        put(MOON, EnumSet.of(SUN, MERCURY), EnumSet.noneOf(Graha.class));
        put(MARS, EnumSet.of(SUN, MOON, JUPITER), EnumSet.of(MERCURY));
        put(MERCURY, EnumSet.of(SUN, VENUS), EnumSet.of(MOON));
        put(JUPITER, EnumSet.of(SUN, MOON, MARS), EnumSet.of(MERCURY, VENUS));
        put(VENUS, EnumSet.of(MERCURY, SATURN), EnumSet.of(SUN, MOON));
        put(SATURN, EnumSet.of(MERCURY, VENUS), EnumSet.of(SUN, MOON, MARS));
        put(RAHU, FRIENDS.get(SATURN), ENEMIES.get(SATURN));   // [VARIANT] Rahu like Saturn
        put(KETU, FRIENDS.get(MARS), ENEMIES.get(MARS));       // [VARIANT] Ketu like Mars
    }

    private FriendshipRules() {
    }

    private static void put(Graha g, Set<Graha> friends, Set<Graha> enemies) {
        FRIENDS.put(g, friends);
        ENEMIES.put(g, enemies);
    }

    /** How {@code of} regards {@code toward}. */
    public static Natural natural(Graha of, Graha toward) {
        if (FRIENDS.get(of).contains(toward)) return Natural.FRIEND;
        if (ENEMIES.get(of).contains(toward)) return Natural.ENEMY;
        return Natural.NEUTRAL;
    }
}
