package guravenamah.web;

import guravenamah.ephemeris.Json;
import guravenamah.jyotish.matching.ChildEffect;
import guravenamah.jyotish.matching.Dominance;
import guravenamah.jyotish.matching.Manner;
import guravenamah.jyotish.matching.NadiEffect;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.Nadi;
import guravenamah.jyotish.model.Nakshatra;
import guravenamah.jyotish.model.Rashi;
import guravenamah.jyotish.model.Tara;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * The display names and wording of jyotish-core's codes, written into the page as it is served: the REST answers refer
 * to planets, nakshatras, nadis, taras and effects by id and to signs by number, and the page keeps no list of its own.
 */
final class PageReference {
    /** Where index.html wants the data. */
    static final String PLACEHOLDER = "{{REFERENCE}}";

    private PageReference() {
    }

    static String into(String page) {
        if (!page.contains(PLACEHOLDER)) throw new IllegalStateException("index.html has no " + PLACEHOLDER);
        return page.replace(PLACEHOLDER, Json.write(data()).replace("<", "\\u003c"));   // cannot end the script element
    }

    static Map<String, Object> data() {
        return HeatServer.ordered("planets", texts(Graha.values(), Graha::western),
                "signs", Arrays.stream(Rashi.values()).map(Rashi::western).toList(),
                "nakshatras", texts(Nakshatra.values(), Nakshatra::displayName),
                "nadis", texts(Nadi.values(), Nadi::displayName),
                "dominance", texts(Dominance.values(), Dominance::text),
                "effects", texts(NadiEffect.values(), NadiEffect::text),
                "taras", texts(Tara.values(), Tara::displayName),
                "taraMeanings", texts(Tara.values(), Tara::meaning),
                "manners", texts(Manner.values(), Manner::text),
                "childEffects", texts(ChildEffect.values(), ChildEffect::text));
    }

    private static <E extends Enum<E>> Map<String, String> texts(E[] codes, Function<E, String> text) {
        Map<String, String> m = new LinkedHashMap<>();
        for (E c : codes) m.put(c.name(), text.apply(c));
        return m;
    }
}
