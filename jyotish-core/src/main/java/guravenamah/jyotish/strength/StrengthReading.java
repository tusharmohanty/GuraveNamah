package guravenamah.jyotish.strength;

import guravenamah.jyotish.Parashari;
import guravenamah.jyotish.model.Afflictions;
import guravenamah.jyotish.model.CharaKarakas;
import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.NeechaBhanga;
import guravenamah.jyotish.model.Shadbala;
import guravenamah.jyotish.model.Yogas;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * What the birth chart's planets carry, gathered from the calculators: nothing is worked out here.
 *
 * @param shadbala the seven, not the nodes
 * @param states   the nine, Sun to Ketu
 */
public record StrengthReading(Map<Graha, Shadbala> shadbala, List<State> states, Yogas yogas, CharaKarakas karakas) {
    /** @param roles the chara karaka roles it holds; Ketu never holds one */
    public record State(Graha graha, Afflictions afflictions, NeechaBhanga neechaBhanga, List<CharaKarakas.Role> roles) {
    }

    public static StrengthReading of(Parashari p, Chart chart, CharaKarakas karakas) {
        return new StrengthReading(p.shadbala().shadbala(chart), Arrays.stream(Graha.values()).map(g -> new State(g,
                p.afflictions().afflictions(chart, g), p.neechaBhanga().neechaBhanga(chart, g),
                Arrays.stream(CharaKarakas.Role.values()).filter(r -> karakas.karakas().getOrDefault(r, List.of()).contains(g)).toList())).toList(),
                p.yogas().yogas(chart), karakas);
    }
}
