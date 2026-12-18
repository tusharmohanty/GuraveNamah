package guravenamah.ephemeris;

import guravenamah.jyotish.model.Graha;
import guravenamah.jyotish.model.Longitude;
import guravenamah.jyotish.model.Pada;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Computed sidereal chart. All longitudes are sidereal degrees 0..360 unless named tropical. */
public record Chart(ChartRequest request, String utc, String utcOffset, double julianDayUt,
                    String engineVersion, double ayanamsa, Body lagna, List<Body> planets,
                    char houseSystem, double[] cusps, double mc) {

    /** One graha, or the lagna when {@code graha} is null. Speed is degrees per day in longitude; Ketu mirrors Rahu. */
    public record Body(Graha graha, double longitude, double tropicalLongitude, double latitude,
                       double speed, double distanceAu) {
        public String name() {
            return graha == null ? "Lagna" : graha.western();
        }

        public boolean retrograde() {
            return speed < 0;
        }

        /** The position as a sign, nakshatra and pada. */
        public Longitude position() {
            return new Longitude(longitude);
        }

        Map<String, Object> toMap(boolean withMotion) {
            Longitude at = position();
            Pada pada = at.nakshatraPada();
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("name", name());
            m.put("longitude", round(longitude, 6));
            m.put("sign", at.rashi().western());
            m.put("rashi", at.rashi().sanskrit());
            m.put("signNumber", at.rashi().number());
            m.put("degreeInSign", round(at.degreeInSign(), 6));
            m.put("dms", Zodiac.dms(at.degreeInSign()));
            m.put("nakshatra", pada.nakshatra().displayName());
            m.put("nakshatraNumber", pada.nakshatra().number());
            m.put("nakshatraLord", pada.nakshatra().lord().western());
            m.put("pada", pada.number());
            m.put("navamsaSign", pada.navamsa().western());
            if (withMotion) {
                m.put("speed", round(speed, 6));
                m.put("retrograde", retrograde());
                m.put("latitude", round(latitude, 6));
                m.put("distanceAu", round(distanceAu, 8));
            }
            m.put("tropicalLongitude", round(tropicalLongitude, 6));
            return m;
        }
    }

    public Body planet(Graha graha) {
        return planets.stream().filter(p -> p.graha() == graha).findFirst().orElseThrow();
    }

    public Map<String, Object> toMap() {
        Map<String, Object> in = new LinkedHashMap<>();
        in.put("date", request.date().toString());
        in.put("time", request.time().toString());
        in.put("timeZone", request.timeZone());
        in.put("latitude", request.latitude());
        in.put("longitude", request.longitude());

        Map<String, Object> aya = new LinkedHashMap<>();
        aya.put("name", request.ayanamsa().name());
        aya.put("degrees", round(ayanamsa, 8));
        aya.put("dms", Zodiac.dms(ayanamsa));

        List<Object> ps = new ArrayList<>();
        for (Body b : planets) ps.add(b.toMap(true));

        List<Object> cs = new ArrayList<>();
        for (int i = 0; i < 12; i++) {
            Longitude cusp = new Longitude(cusps[i]);
            Map<String, Object> c = new LinkedHashMap<>();
            c.put("house", i + 1);
            c.put("longitude", round(cusps[i], 6));
            c.put("sign", cusp.rashi().western());
            c.put("dms", Zodiac.dms(cusp.degreeInSign()));
            cs.add(c);
        }
        Map<String, Object> houses = new LinkedHashMap<>();
        houses.put("system", String.valueOf(houseSystem));
        houses.put("cusps", cs);
        houses.put("mc", round(mc, 6));

        Map<String, Object> m = new LinkedHashMap<>();
        m.put("input", in);
        m.put("utc", utc);
        m.put("utcOffset", utcOffset);
        m.put("julianDayUt", round(julianDayUt, 8));
        m.put("engine", "Swiss Ephemeris " + engineVersion + " (sepl_18/semo_18 data files)");
        m.put("ayanamsa", aya);
        m.put("nodeType", request.trueNode() ? "true" : "mean");
        m.put("lagna", lagna.toMap(false));
        m.put("planets", ps);
        m.put("houses", houses);
        return m;
    }

    static double round(double v, int places) {
        double f = Math.pow(10, places);
        return Math.round(v * f) / f;
    }
}
