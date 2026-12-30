package guravenamah.jyotish.model;

/** The 27 yogas of the panchanga, each 13°20' of the Sun's and the Moon's sidereal longitudes added together. */
public enum NityaYoga {
    VISHKAMBHA, PRITI, AYUSHMAN, SAUBHAGYA, SHOBHANA, ATIGANDA, SUKARMA, DHRITI, SHULA, GANDA, VRIDDHI, DHRUVA, VYAGHATA, HARSHANA,
    VAJRA, SIDDHI, VYATIPATA, VARIYANA, PARIGHA, SHIVA, SIDDHA, SADHYA, SHUBHA, SHUKLA, BRAHMA, INDRA, VAIDHRITI;

    /** 13°20'. */
    public static final double SPAN = 360.0 / 27;

    /** The yoga running when the Sun and Moon are at these sidereal longitudes. */
    public static NityaYoga of(Longitude sun, Longitude moon) {
        return values()[(int) ((sun.degrees() + moon.degrees()) % 360 / SPAN) % values().length];
    }

    public int number() {
        return ordinal() + 1;
    }

    /** "Ayushman". */
    public String displayName() {
        return Names.display(this);
    }
}
