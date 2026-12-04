package guravenamah.jyotish.model;

/**
 * Six-fold strength of one graha (BPHS ch. 27), all in virupas (60 virupas = 1 rupa).
 */
public record Shadbala(Graha graha, Sthana sthana, double dig, Kala kala, double chesta, double naisargika,
                       double drik, double requiredRupas) {

    public record Sthana(double uccha, double saptavargaja, double ojayugma, double kendradi, double drekkana) {
        public double total() {
            return uccha + saptavargaja + ojayugma + kendradi + drekkana;
        }
    }

    public record Kala(double nathonnata, double paksha, double tribhaga, double abda, double masa, double vara,
                       double hora, double ayana, double yuddha) {
        public double total() {
            return nathonnata + paksha + tribhaga + abda + masa + vara + hora + ayana + yuddha;
        }
    }

    public double totalVirupas() {
        return sthana.total() + dig + kala.total() + chesta + naisargika + drik;
    }

    public double totalRupas() {
        return totalVirupas() / 60.0;
    }

    /** Total over required minimum (BPHS 27.32-33); 1.0 or more is strong. */
    public double ratio() {
        return totalRupas() / requiredRupas;
    }

    public boolean isStrong() {
        return ratio() >= 1.0;
    }
}
