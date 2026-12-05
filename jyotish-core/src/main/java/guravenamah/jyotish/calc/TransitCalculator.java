package guravenamah.jyotish.calc;

import guravenamah.jyotish.model.Chart;
import guravenamah.jyotish.model.Transit;
import guravenamah.jyotish.model.TransitEvent;

import java.time.Instant;
import java.util.List;

/** Transits (gochara) against a natal chart. */
public interface TransitCalculator {
    /** Every graha's position at an instant, read against the natal chart. */
    List<Transit> transits(Chart natal, Instant when);

    /** Sign ingresses and stations between two instants, in time order. The Moon is left out. */
    List<TransitEvent> events(Instant from, Instant to);
}
