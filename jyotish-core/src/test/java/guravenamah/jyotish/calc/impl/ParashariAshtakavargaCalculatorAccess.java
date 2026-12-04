package guravenamah.jyotish.calc.impl;

/** Test access to the package-private reductions. */
public final class ParashariAshtakavargaCalculatorAccess {
    private ParashariAshtakavargaCalculatorAccess() {
    }

    public static int[] trikona(int[] in) {
        return ParashariAshtakavargaCalculator.trikonaShodhana(in);
    }

    public static int[] ekadhipatya(int[] in, boolean[] occupied) {
        return ParashariAshtakavargaCalculator.ekadhipatyaShodhana(in, occupied);
    }
}
