package guravenamah.jyotish.model;

import java.text.Normalizer;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

/**
 * Finds a constant from a written name. Names are only for input and display: everything else refers to the constant.
 * Spellings that differ only in transliteration are the same name (Aswini, Ashvini, Aśvinī). A name that is not
 * known finds nothing; there is no guessing.
 */
final class Names<E extends Enum<E>> {
    private final Map<String, E> byName = new HashMap<>();

    /** @throws IllegalStateException if two constants share a name */
    Names(E[] values, Function<E, List<String>> names) {
        for (E e : values) {
            for (String n : names.apply(e)) {
                E other = byName.putIfAbsent(fold(n), e);
                if (other != null && other != e) throw new IllegalStateException(n + " names both " + other + " and " + e);
            }
        }
    }

    Optional<E> find(String name) {
        return name == null ? Optional.empty() : Optional.ofNullable(byName.get(fold(name)));
    }

    /** PURVA_PHALGUNI as "Purva Phalguni". */
    static String display(Enum<?> e) {
        StringBuilder s = new StringBuilder();
        for (String word : e.name().split("_")) {
            if (!s.isEmpty()) s.append(' ');
            s.append(word.charAt(0)).append(word.substring(1).toLowerCase(Locale.ROOT));
        }
        return s.toString();
    }

    /** One spelling for all transliterations: no accents or spaces, sh = s, aspirated = plain, w = v, oo = u, ee = i. */
    static String fold(String name) {
        String s = Normalizer.normalize(name, Normalizer.Form.NFC).toLowerCase(Locale.ROOT).replace("ṛ", "ri");
        s = Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("[^a-z]", "");
        return s.replaceAll("([bcdgkpst])h", "$1")
                .replace('w', 'v')
                .replace("oo", "u")
                .replace("ee", "i")
                .replaceAll("(.)\\1+", "$1");
    }
}
