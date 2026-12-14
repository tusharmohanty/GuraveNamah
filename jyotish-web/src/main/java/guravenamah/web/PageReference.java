package guravenamah.web;

import guravenamah.ephemeris.Json;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.Rashi;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The display names of the planets and signs, written into the page as it is served: the REST answers refer to planets
 * by id and to signs by number, and the page keeps no list of its own.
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
        Map<String, Object> planets = new LinkedHashMap<>();
        for (Graha g : Graha.values()) planets.put(g.name(), g.western());
        return HeatServer.ordered("planets", planets, "signs", Arrays.stream(Rashi.values()).map(Rashi::western).toList());
    }
}
