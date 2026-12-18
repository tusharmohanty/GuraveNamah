package guravenamah.jyotish.matching;

import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Citation;
import guravenamah.jyotish.model.Nakshatra;
import guravenamah.jyotish.model.Work;

import java.util.ArrayList;
import java.util.List;

/**
 * Everyone in a family read against everyone else by tara: the canonical result, which services and pages only format
 * (confirmed/relatives-tara.md). A family of four gives 4 x 3 = 12 relations.
 */
public record FamilyTaras(List<Member> members) {
    public static final Citation SOURCE = new Citation(Work.BRIHAT_NAKSHATRA, "Navatara relationships", "42–45", "Garga",
            "confirmed/relatives-tara.md", "The tone is our label for the manner, not the book's.");

    public enum Role { HUSBAND, WIFE, CHILD }

    /** @param janma the member's janma nakshatra, the Moon's at birth */
    public record Member(Role role, Nakshatra janma) {
        public static Member of(Role role, Chart chart) {
            return new Member(role, chart.janmaNakshatra());
        }
    }

    /** What member {@code to} is to member {@code from}: places in {@link #members()}, as twins are otherwise alike. */
    public record Pair(int from, int to, TaraRelation relation) {
    }

    public FamilyTaras {
        members = List.copyOf(members);
        if (members.size() < 2) throw new IllegalArgumentException("a family needs at least two members to compare");
    }

    /** Every ordered pair, all of the first member's relatives first. */
    public List<Pair> pairs() {
        List<Pair> out = new ArrayList<>();
        for (int i = 0; i < members.size(); i++) {
            for (int j = 0; j < members.size(); j++) {
                if (i == j) continue;
                Member to = members.get(j);
                out.add(new Pair(i, j, new TaraRelation(members.get(i).janma(), to.janma(), to.role() == Role.CHILD)));
            }
        }
        return out;
    }
}
