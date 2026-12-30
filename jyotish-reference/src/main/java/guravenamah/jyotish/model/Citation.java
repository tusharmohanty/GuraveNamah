package guravenamah.jyotish.model;

import java.util.Objects;

/**
 * Where a rule comes from. A canonical result carries one, so whoever receives it can look the rule up.
 *
 * @param work     the book
 * @param section  the heading the passage stands under
 * @param pages    the printed pages, as "15" or "42–45"; null for a work without pages
 * @param after    the older authority the book itself names, or null
 * @param rule     the file in this repository where the owner confirmed the rule
 * @param note     what in the result is ours and not the book's, or null
 */
public record Citation(Work work, String section, String pages, String after, String rule, String note) {
    public Citation {
        Objects.requireNonNull(work, "work");
        Objects.requireNonNull(section, "section");
        Objects.requireNonNull(rule, "rule");
    }

    /** The citation in one line, for display. */
    public String text() {
        return work.author() + ", " + work.title() + " (" + work.edition() + "), \"" + section + "\""
                + (pages == null ? "" : (pages.contains("–") ? ", pp. " : ", p. ") + pages) + (after == null ? "" : ", after " + after);
    }
}
