package guravenamah.jyotish.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * The nine taras, in counting order, with what each stands for. Which nakshatras and planet a tara has depends on where
 * the count starts: {@link Navatara} (confirmed/navatara.md). The last names are other names that {@link #find} accepts.
 */
public enum Tara {
    JANMA("the self, well-being and life"),
    SAMPAT("wealth, gain and prosperity"),
    VIPAT("misfortune, obstacles and hindrances", "Vipata"),
    KSHEMA("ease, security and protection, freedom from disease"),
    PRATYARI("an enemy who is an equal match, and the suffering they inflict"),
    SADHAKA("skill, accomplishment and supporters"),
    VADHA("destruction and death", "Naidhana"),
    MITRA("friends, spouse and associates, agreements"),
    ATIMITRA("friendship beyond the ordinary, a spiritual bond", "Parama Mitra");

    private static final Names<Tara> NAMES = new Names<>(values(), t -> {
        List<String> all = new ArrayList<>(t.otherNames);
        all.add(t.displayName());
        return all;
    });

    private final String meaning;
    private final List<String> otherNames;

    Tara(String meaning, String... otherNames) {
        this.meaning = meaning;
        this.otherNames = List.of(otherNames);
    }

    /** Any usual spelling, with or without accents: Vipata, Kṣema, Parama Mitra. Empty if the name is not known. */
    public static Optional<Tara> find(String name) {
        return NAMES.find(name);
    }

    /** 1 for Janma to 9 for Atimitra. */
    public int number() {
        return ordinal() + 1;
    }

    /** "Janma". */
    public String displayName() {
        return Names.display(this);
    }

    /** "wealth, gain and prosperity". */
    public String meaning() {
        return meaning;
    }
}
