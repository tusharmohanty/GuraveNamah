package guravenamah.jyotish.scoring;

import guravenamah.jyotish.model.Graha;

import java.util.List;
import java.util.Map;

/** The five-layer reading of a chart: nine planets and twelve houses. */
public record ChartScore(Map<Graha, PlanetScore> planets, List<HouseScore> houses) {
    public HouseScore house(int n) {
        return houses.get(n - 1);
    }
}
