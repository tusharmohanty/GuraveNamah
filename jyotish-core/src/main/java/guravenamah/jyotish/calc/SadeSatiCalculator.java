package guravenamah.jyotish.calc;

import guravenamah.jyotish.life.SadeSati;
import guravenamah.jyotish.model.Rashi;

import java.util.List;

/** When Saturn passes the birth Moon's sign and its neighbours. */
public interface SadeSatiCalculator {
    /** Every Sade Sati with any part between two Julian days (UT), whole, in order of time. */
    List<SadeSati> between(Rashi moon, double fromJd, double toJd);
}
