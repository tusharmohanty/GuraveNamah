package guravenamah.web;

import guravenamah.ephemeris.Json;
import guravenamah.jyotish.drishti.DrishtiReading;
import guravenamah.jyotish.matching.ChildEffect;
import guravenamah.jyotish.matching.Dominance;
import guravenamah.jyotish.matching.Manner;
import guravenamah.jyotish.matching.NadiEffect;
import guravenamah.jyotish.model.CharaKarakas;
import guravenamah.jyotish.model.Dignity;
import guravenamah.jyotish.model.Gandanta;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.House;
import guravenamah.jyotish.model.Karana;
import guravenamah.jyotish.model.Nadi;
import guravenamah.jyotish.model.NityaYoga;
import guravenamah.jyotish.model.Offering;
import guravenamah.jyotish.model.Rashi;
import guravenamah.jyotish.model.SpecialNakshatra;
import guravenamah.jyotish.model.Star;
import guravenamah.jyotish.model.Tara;
import guravenamah.jyotish.model.Tithi;
import guravenamah.jyotish.model.Vara;
import guravenamah.jyotish.pravesh.Choice;
import guravenamah.jyotish.special.Basis;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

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
                "nakshatras", Star.all().stream().collect(Collectors.toMap(Star::name, Star::displayName, (a, b) -> a, LinkedHashMap::new)),
                "nadis", texts(Nadi.values(), Nadi::displayName),
                "dominance", texts(Dominance.values(), Dominance::text),
                "effects", texts(NadiEffect.values(), NadiEffect::text),
                "taras", texts(Tara.values(), Tara::displayName),
                "taraMeanings", texts(Tara.values(), Tara::meaning),
                "specials", texts(SpecialNakshatra.values(), SpecialNakshatra::displayName),
                "specialMeanings", texts(SpecialNakshatra.values(), SpecialNakshatra::meaning),
                "bases", texts(Basis.values(), Basis::text),
                "gandantas", texts(Gandanta.values(), Gandanta::displayName),
                "tithis", texts(Tithi.values(), Tithi::displayName),
                "varas", texts(Vara.values(), Vara::displayName),
                "varaYears", texts(Vara.values(), Vara::year), "varaYearSource", HeatServer.source(Vara.YEAR_SOURCE),
                "houses", Arrays.stream(House.values()).map(House::signifies).toList(), "housesSource", HeatServer.source(House.SOURCE),
                "yogas", texts(NityaYoga.values(), NityaYoga::displayName), "karanas", texts(Karana.values(), Karana::displayName),
                "karakas", texts(CharaKarakas.Role.values(), CharaKarakas.Role::displayName),
                "drishtiSources", HeatServer.ordered("graha", HeatServer.source(DrishtiReading.GRAHA_SOURCE), "rashi", HeatServer.source(DrishtiReading.RASHI_SOURCE)),
                "choices", texts(Choice.values(), Choice::text),
                "dignities", texts(Dignity.values(), Dignity::text),
                "remedy", HeatServer.ordered("text", Offering.REMEDY, "offerings", texts(Offering.values(), Offering::displayName),
                        "brings", texts(Offering.values(), Offering::brings), "source", HeatServer.source(Offering.SOURCE)),
                "manners", texts(Manner.values(), Manner::text),
                "childEffects", texts(ChildEffect.values(), ChildEffect::text));
    }

    private static <E extends Enum<E>> Map<String, String> texts(E[] codes, Function<E, String> text) {
        Map<String, String> m = new LinkedHashMap<>();
        for (E c : codes) m.put(c.name(), text.apply(c));
        return m;
    }
}
