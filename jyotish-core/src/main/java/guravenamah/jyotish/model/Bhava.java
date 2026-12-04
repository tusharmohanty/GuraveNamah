package guravenamah.jyotish.model;

import java.util.List;

/**
 * A house in a whole-sign chart: house {@code number} (1 = lagna) occupies {@code rashi}.
 */
public record Bhava(int number, Rashi rashi, List<Graha> occupants) {
    public Bhava {
        if (number < 1 || number > 12) throw new IllegalArgumentException("house number 1..12: " + number);
        occupants = List.copyOf(occupants);
    }

    public Graha lord() {
        return rashi.lord();
    }

    public boolean isKendra() {
        return number == 1 || number == 4 || number == 7 || number == 10;
    }

    public boolean isTrikona() {
        return number == 1 || number == 5 || number == 9;
    }

    public boolean isDusthana() {
        return number == 6 || number == 8 || number == 12;
    }

    public boolean isUpachaya() {
        return number == 3 || number == 6 || number == 10 || number == 11;
    }
}
