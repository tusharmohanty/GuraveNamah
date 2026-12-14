package guravenamah.jyotish.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

/**
 * The 27 nakshatras in order, each with its lord and nadi (confirmed/nakshatras.md). {@link #number()} is 1 for
 * Ashwini. This is the only place these facts are written down: the number, start, padas and the lists by lord or
 * nadi are worked out from it. The last names are other spellings that {@link #find} accepts.
 */
public enum Nakshatra {
    ASHWINI(Graha.KETU, Nadi.ADYA),
    BHARANI(Graha.VENUS, Nadi.MADHYA),
    KRITTIKA(Graha.SUN, Nadi.ANTYA),
    ROHINI(Graha.MOON, Nadi.ANTYA),
    MRIGASHIRA(Graha.MARS, Nadi.MADHYA, "Mrigashirsha"),
    ARDRA(Graha.RAHU, Nadi.ADYA),
    PUNARVASU(Graha.JUPITER, Nadi.ADYA),
    PUSHYA(Graha.SATURN, Nadi.MADHYA),
    ASHLESHA(Graha.MERCURY, Nadi.ANTYA),
    MAGHA(Graha.KETU, Nadi.ANTYA),
    PURVA_PHALGUNI(Graha.VENUS, Nadi.MADHYA),
    UTTARA_PHALGUNI(Graha.SUN, Nadi.ADYA),
    HASTA(Graha.MOON, Nadi.ADYA),
    CHITRA(Graha.MARS, Nadi.MADHYA),
    SWATI(Graha.RAHU, Nadi.ANTYA),
    VISHAKHA(Graha.JUPITER, Nadi.ANTYA),
    ANURADHA(Graha.SATURN, Nadi.MADHYA),
    JYESHTHA(Graha.MERCURY, Nadi.ADYA),
    MULA(Graha.KETU, Nadi.ADYA),
    PURVA_ASHADHA(Graha.VENUS, Nadi.MADHYA, "Purvashadh"),
    UTTARA_ASHADHA(Graha.SUN, Nadi.ANTYA, "Uttarashadh"),
    SHRAVANA(Graha.MOON, Nadi.ANTYA),
    DHANISHTA(Graha.MARS, Nadi.MADHYA),
    SHATABHISHA(Graha.RAHU, Nadi.ADYA, "Shatabhishaj"),
    PURVA_BHADRAPADA(Graha.JUPITER, Nadi.ADYA, "Purvabhadra"),
    UTTARA_BHADRAPADA(Graha.SATURN, Nadi.MADHYA, "Uttarabhadra"),
    REVATI(Graha.MERCURY, Nadi.ANTYA);

    /** 13°20'. */
    public static final double SPAN = 360.0 / 27.0;

    private static final Names<Nakshatra> NAMES = new Names<>(values(), n -> {
        List<String> all = new ArrayList<>(n.otherNames);
        all.add(n.displayName());
        return all;
    });

    private final Graha lord;
    private final Nadi nadi;
    private final List<String> otherNames;

    Nakshatra(Graha lord, Nadi nadi, String... otherNames) {
        this.lord = lord;
        this.nadi = nadi;
        this.otherNames = List.of(otherNames);
    }

    /** Any usual spelling, with or without accents: Aswini, Kṛttikā, Poonarvasu. Empty if the name is not known. */
    public static Optional<Nakshatra> find(String name) {
        return NAMES.find(name);
    }

    /** Ketu: Ashwini, Magha, Mula. */
    public static List<Nakshatra> ruledBy(Graha lord) {
        return Arrays.stream(values()).filter(n -> n.lord == lord).toList();
    }

    public static List<Nakshatra> in(Nadi nadi) {
        return Arrays.stream(values()).filter(n -> n.nadi == nadi).toList();
    }

    /** The nine lords in nakshatra order, Ketu to Mercury: the order of the Vimshottari dashas. */
    public static List<Graha> lordsInOrder() {
        return Arrays.stream(values()).map(Nakshatra::lord).distinct().toList();
    }

    public int number() {
        return ordinal() + 1;
    }

    /** "Purva Phalguni". */
    public String displayName() {
        return Names.display(this);
    }

    public Graha lord() {
        return lord;
    }

    public Nadi nadi() {
        return nadi;
    }

    /** Degrees from 0° Aries. */
    public double start() {
        return ordinal() * SPAN;
    }

    public List<Pada> padas() {
        return IntStream.rangeClosed(1, 4).mapToObj(i -> new Pada(this, i)).toList();
    }
}
