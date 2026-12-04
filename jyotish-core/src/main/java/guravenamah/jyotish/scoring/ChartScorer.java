package guravenamah.jyotish.scoring;

import guravenamah.jyotish.model.Chart;

/** Scores a timed chart with the Planet Strength Model. */
public interface ChartScorer {
    ChartScore score(Chart chart);
}
