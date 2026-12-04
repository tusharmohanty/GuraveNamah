package guravenamah.jyotish.scoring;

import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.Yogas;

import java.util.List;
import java.util.Map;

/** The five-layer reading of a chart: nine planets, twelve houses and the yogas found. */
public record ChartScore(Map<Graha, PlanetScore> planets, List<HouseScore> houses, Yogas yogas) {
    public HouseScore house(int n) {
        return houses.get(n - 1);
    }
}
