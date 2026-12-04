package guravenamah.jyotish.calc;

import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.Shadbala;

import java.util.Map;

/** Shadbala for the seven grahas (not Rahu or Ketu). Needs a timed chart (julian day and MC). */
public interface ShadbalaCalculator {
    /** All seven at once; yuddha bala needs the others' totals. */
    Map<Graha, Shadbala> shadbala(Chart chart);
}
