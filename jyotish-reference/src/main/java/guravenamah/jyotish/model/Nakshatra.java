package guravenamah.jyotish.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

/**
 * The 27 nakshatras in order, each with its lord, nadi and tattva (confirmed/nakshatras.md). {@link #number()} is 1
 * for Ashwini. This is the only place these facts are written down: the number, start, padas and the lists by lord,
 * nadi or tattva are worked out from it. The last names are other spellings that {@link #find} accepts.
 */
public enum Nakshatra implements Star {
    ASHWINI(Graha.KETU, Nadi.ADYA, Tattva.PRITHVI),
    BHARANI(Graha.VENUS, Nadi.MADHYA, Tattva.PRITHVI),
    KRITTIKA(Graha.SUN, Nadi.ANTYA, Tattva.PRITHVI),
    ROHINI(Graha.MOON, Nadi.ANTYA, Tattva.PRITHVI),
    MRIGASHIRA(Graha.MARS, Nadi.MADHYA, Tattva.PRITHVI, "Mrigashirsha"),
    ARDRA(Graha.RAHU, Nadi.ADYA, Tattva.JALA),
    PUNARVASU(Graha.JUPITER, Nadi.ADYA, Tattva.JALA),
    PUSHYA(Graha.SATURN, Nadi.MADHYA, Tattva.JALA),
    ASHLESHA(Graha.MERCURY, Nadi.ANTYA, Tattva.JALA),
    MAGHA(Graha.KETU, Nadi.ANTYA, Tattva.JALA),
    PURVA_PHALGUNI(Graha.VENUS, Nadi.MADHYA, Tattva.JALA),
    UTTARA_PHALGUNI(Graha.SUN, Nadi.ADYA, Tattva.AGNI),
    HASTA(Graha.MOON, Nadi.ADYA, Tattva.AGNI),
    CHITRA(Graha.MARS, Nadi.MADHYA, Tattva.AGNI),
    SWATI(Graha.RAHU, Nadi.ANTYA, Tattva.AGNI),
    VISHAKHA(Graha.JUPITER, Nadi.ANTYA, Tattva.AGNI),
    ANURADHA(Graha.SATURN, Nadi.MADHYA, Tattva.VAYU),
    JYESHTHA(Graha.MERCURY, Nadi.ADYA, Tattva.VAYU),
    MULA(Graha.KETU, Nadi.ADYA, Tattva.VAYU),
    PURVA_ASHADHA(Graha.VENUS, Nadi.MADHYA, Tattva.VAYU, "Purvashadh"),
    UTTARA_ASHADHA(Graha.SUN, Nadi.ANTYA, Tattva.VAYU, "Uttarashadh"),
    SHRAVANA(Graha.MOON, Nadi.ANTYA, Tattva.VAYU),
    DHANISHTA(Graha.MARS, Nadi.MADHYA, Tattva.AKASHA),
    SHATABHISHA(Graha.RAHU, Nadi.ADYA, Tattva.AKASHA, "Shatabhishaj"),
    PURVA_BHADRAPADA(Graha.JUPITER, Nadi.ADYA, Tattva.AKASHA, "Purvabhadra"),
    UTTARA_BHADRAPADA(Graha.SATURN, Nadi.MADHYA, Tattva.AKASHA, "Uttarabhadra"),
    REVATI(Graha.MERCURY, Nadi.ANTYA, Tattva.AKASHA);

    /** 13°20'. */
    public static final double SPAN = 360.0 / 27.0;

    private static final Names<Nakshatra> NAMES = new Names<>(values(), n -> {
        List<String> all = new ArrayList<>(n.otherNames);
        all.add(n.displayName());
        return all;
    });

    private final Graha lord;
    private final Nadi nadi;
    private final Tattva tattva;
    private final List<String> otherNames;

    Nakshatra(Graha lord, Nadi nadi, Tattva tattva, String... otherNames) {
        this.lord = lord;
        this.nadi = nadi;
        this.tattva = tattva;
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

    /** Prithvi: Ashwini to Mrigashira. */
    public static List<Nakshatra> in(Tattva tattva) {
        return Arrays.stream(values()).filter(n -> n.tattva == tattva).toList();
    }

    /** The nine lords in nakshatra order, Ketu to Mercury: the order of the Vimshottari dashas. */
    public static List<Graha> lordsInOrder() {
        return Arrays.stream(values()).map(Nakshatra::lord).distinct().toList();
    }

    public int number() {
        return ordinal() + 1;
    }

    /** "Purva Phalguni". */
    @Override
    public String displayName() {
        return Names.display(this);
    }

    @Override
    public Graha lord() {
        return lord;
    }

    /** Krittika: Aries and Taurus. */
    @Override
    public List<Rashi> rashis() {
        return padas().stream().map(Pada::rashi).distinct().toList();
    }

    @Override
    public boolean holds(Longitude l) {
        return l.nakshatra() == this;
    }

    public Nadi nadi() {
        return nadi;
    }

    /** The element that rules it; not the element of the sign it lies in. */
    public Tattva tattva() {
        return tattva;
    }

    /** Degrees from 0° Aries. */
    public double start() {
        return ordinal() * SPAN;
    }

    public List<Pada> padas() {
        return IntStream.rangeClosed(1, 4).mapToObj(i -> new Pada(this, i)).toList();
    }
}
