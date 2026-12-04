package guravenamah.jyotish.model;

/** The sixteen vargas of BPHS ch. 6 (shodasha varga). Only the division number is stored here. */
public enum Varga {
    D1(1, "Rashi"), D2(2, "Hora"), D3(3, "Drekkana"), D4(4, "Chaturthamsa"), D7(7, "Saptamsa"),
    D9(9, "Navamsa"), D10(10, "Dasamsa"), D12(12, "Dwadasamsa"), D16(16, "Shodasamsa"),
    D20(20, "Vimsamsa"), D24(24, "Chaturvimsamsa"), D27(27, "Bhamsa"), D30(30, "Trimsamsa"),
    D40(40, "Khavedamsa"), D45(45, "Akshavedamsa"), D60(60, "Shashtyamsa");

    public final int division;
    public final String sanskrit;

    Varga(int division, String sanskrit) {
        this.division = division;
        this.sanskrit = sanskrit;
    }
}
