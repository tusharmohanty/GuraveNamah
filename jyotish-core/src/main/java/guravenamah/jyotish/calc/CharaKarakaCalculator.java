package guravenamah.jyotish.calc;

import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.CharaKarakas;

/** Jaimini/BPHS chara karakas and karakamsa. */
public interface CharaKarakaCalculator {
    CharaKarakas charaKarakas(Chart chart);
}
