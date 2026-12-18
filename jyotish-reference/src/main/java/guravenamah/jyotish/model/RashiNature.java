package guravenamah.jyotish.model;

import java.util.List;
import java.util.Objects;

/**
 * What a sign is like, as Sanjay Rath describes it in his lecture on the rashis (confirmed/rashi-nature.md). Each list
 * holds separate points, and is empty where the lecture gives none or the owner has left the point open. A point ending
 * in a house, as "(6th house)", he gave for the house of the sign's number counted from Aries.
 *
 * @param symbol           the figure that stands for the sign
 * @param nature           its traits, good or neither
 * @param weaknesses       the traits that are faults or do harm
 * @param signifies        what the sign stands for
 * @param rulesAndRemedies rules for reading it, and remedies
 */
public record RashiNature(String symbol, List<String> nature, List<String> weaknesses, List<String> signifies,
                          List<String> rulesAndRemedies) {
    public RashiNature {
        Objects.requireNonNull(symbol, "symbol");
        nature = List.copyOf(nature);
        weaknesses = List.copyOf(weaknesses);
        signifies = List.copyOf(signifies);
        rulesAndRemedies = List.copyOf(rulesAndRemedies);
    }

    static RashiNature of(Rashi rashi) {
        return switch (rashi) {
            case ARIES -> new RashiNature("ram or mountain goat",
                    List.of("fearless, sure-footed, courageous", "a strong sense of balance"),
                    List.of("headstrong", "pushes rivals aside", "can turn cruel"),
                    List.of("the head", "balance in movement", "courage to face life"),
                    List.of());
            case TAURUS -> new RashiNature("bull",
                    List.of("determination"),
                    List.of("stubbornness"),
                    List.of("prosperity", "Shiva's blessings"),
                    List.of());
            case GEMINI -> new RashiNature("a man with a club guarding a woman playing the veena",
                    List.of("the union of protector (man) and creator (woman)"),
                    List.of(),
                    List.of("couples, marriage, people coming together", "creation and procreation (3rd house)"),
                    List.of());
            case CANCER -> new RashiNature("crab",
                    List.of("emotional", "ruled by the Moon"),
                    List.of("jealousy", "pulls down whoever rises", "insists everyone stay equal"),
                    List.of("mother, blood, the heart, cure, doctors", "society"),
                    List.of());
            case LEO -> new RashiNature("lion",
                    List.of("fixed", "territorial", "controlling", "must be the boss", "lets no one in or out"),
                    List.of(),
                    List.of(),
                    List.of());
            case VIRGO -> new RashiNature("a lady alone in a boat without oars, holding corn and a lamp",
                    List.of("purity"),
                    List.of(),
                    List.of("purity, cleanliness, sexuality, celibacy (6th house)"),
                    List.of());
            case LIBRA -> new RashiNature("a man holding a balance",
                    List.of(),
                    List.of(),
                    List.of("business, trade, meeting people, discussion: the chart's marketplace (7th house)"),
                    List.of());
            case SCORPIO -> new RashiNature("scorpion",
                    List.of("hidden, underground"),
                    List.of("unforgiving, poisonous, acts without understanding"),
                    List.of("past-life karmas waiting to punish"),
                    List.of());
            case SAGITTARIUS -> new RashiNature("centaur: horse below, man with a bow above, which he calls a Rahu symbol",
                    List.of("a transition sign"),
                    List.of("doubt, lack of faith, fighting the teacher (its Rahu side)"),
                    List.of("Veda and dharma", "Veda Vyasa",
                            "library, university and temple, and also a battlefield (9th house)"),
                    List.of("two paths: learning (Ketu) or battle (Rahu)",
                            "remedy: worshipping Ganesha or Hanuman removes Rahu's effect on the 9th",
                            "Guru Purnima is the full Moon in Sagittarius"));
            case CAPRICORN -> new RashiNature("makara (a goat is acceptable): a sweet deer-like head, a crocodile-like body",
                    List.of("looks harmless"),
                    List.of("deadly once it seizes you"),
                    List.of("the sign of Kali Yuga", "where karma is measured", "the ledger of all karma (10th house)"),
                    List.of());
            case AQUARIUS -> new RashiNature("a man carrying a water pot",
                    List.of(),
                    List.of("mismanaging water and blood: storing it falsely"),
                    List.of("heart disease (hridroga)"),
                    List.of());
            case PISCES -> new RashiNature("two fish, one swimming up (spiritual), one down (material)",
                    List.of("freedom", "the power to free one completely (jeevanmukta)"),
                    List.of(),
                    List.of("giving and expenditure (12th house)"),
                    List.of("spending for spiritual ends leads to moksha", "spending for material ends denies it",
                            "the choice is the person's"));
        };
    }
}
