package guravenamah.jyotish;

import guravenamah.jyotish.calc.AfflictionCalculator;
import guravenamah.jyotish.calc.AshtakavargaCalculator;
import guravenamah.jyotish.calc.AspectCalculator;
import guravenamah.jyotish.calc.CharaKarakaCalculator;
import guravenamah.jyotish.calc.ChartBuilder;
import guravenamah.jyotish.calc.DignityCalculator;
import guravenamah.jyotish.calc.LordshipCalculator;
import guravenamah.jyotish.calc.NaturalNatureCalculator;
import guravenamah.jyotish.calc.NeechaBhangaCalculator;
import guravenamah.jyotish.calc.RelationshipCalculator;
import guravenamah.jyotish.calc.SadeSatiCalculator;
import guravenamah.jyotish.calc.ShadbalaCalculator;
import guravenamah.jyotish.calc.SkyCalculator;
import guravenamah.jyotish.calc.TithiPraveshCalculator;
import guravenamah.jyotish.calc.VargaCalculator;
import guravenamah.jyotish.calc.TransitCalculator;
import guravenamah.jyotish.calc.VimshottariCalculator;
import guravenamah.jyotish.calc.YogaCalculator;
import guravenamah.jyotish.calc.impl.BlendedCharaKarakaCalculator;
import guravenamah.jyotish.calc.impl.ParashariAfflictionCalculator;
import guravenamah.jyotish.calc.impl.ParashariAshtakavargaCalculator;
import guravenamah.jyotish.calc.impl.ParashariAspectCalculator;
import guravenamah.jyotish.calc.impl.ParashariDignityCalculator;
import guravenamah.jyotish.calc.impl.ParashariLordshipCalculator;
import guravenamah.jyotish.calc.impl.ParashariNaturalNatureCalculator;
import guravenamah.jyotish.calc.impl.ParashariNeechaBhangaCalculator;
import guravenamah.jyotish.calc.impl.ParashariRelationshipCalculator;
import guravenamah.jyotish.calc.impl.ParashariShadbalaCalculator;
import guravenamah.jyotish.calc.impl.ParashariVargaCalculator;
import guravenamah.jyotish.calc.impl.ParashariTransitCalculator;
import guravenamah.jyotish.calc.impl.ParashariVimshottariCalculator;
import guravenamah.jyotish.calc.impl.ParashariYogaCalculator;
import guravenamah.jyotish.calc.impl.SwissEphSadeSatiCalculator;
import guravenamah.jyotish.calc.impl.SwissEphSkyCalculator;
import guravenamah.jyotish.calc.impl.SwissEphSolarYear;
import guravenamah.jyotish.calc.impl.SwissEphTithiPraveshCalculator;
import guravenamah.jyotish.calc.impl.SwissEphChartBuilder;
import guravenamah.jyotish.model.Conventions;

/**
 * One place that wires the Parashari implementations together for a set of conventions.
 * Later layers (strength, yogas, dashas, scoring) take their calculators from here.
 */
public record Parashari(Conventions conventions, ChartBuilder charts, AspectCalculator aspects,
                        RelationshipCalculator relationships, DignityCalculator dignity,
                        LordshipCalculator lordship, VargaCalculator vargas, NaturalNatureCalculator nature,
                        NeechaBhangaCalculator neechaBhanga, AfflictionCalculator afflictions,
                        SkyCalculator sky, ShadbalaCalculator shadbala,
                        AshtakavargaCalculator ashtakavarga, CharaKarakaCalculator charaKarakas,
                        VimshottariCalculator vimshottari, YogaCalculator yogas,
                        TransitCalculator transits, TithiPraveshCalculator tithiPravesh,
                        SadeSatiCalculator sadeSati) {

    public static Parashari create(Conventions c) {
        RelationshipCalculator rel = new ParashariRelationshipCalculator();
        AspectCalculator asp = new ParashariAspectCalculator(c);
        DignityCalculator dig = new ParashariDignityCalculator(c, rel);
        NaturalNatureCalculator nat = new ParashariNaturalNatureCalculator(c);
        SwissEphSolarYear year = new SwissEphSolarYear();
        SkyCalculator sky = new SwissEphSkyCalculator();
        LordshipCalculator lord = new ParashariLordshipCalculator();
        SwissEphChartBuilder charts = new SwissEphChartBuilder(c);
        ParashariAshtakavargaCalculator av = new ParashariAshtakavargaCalculator();
        return new Parashari(c, charts, asp, rel, dig, lord,
                new ParashariVargaCalculator(), nat, new ParashariNeechaBhangaCalculator(c, dig, asp),
                new ParashariAfflictionCalculator(c, nat, asp, dig, lord), sky,
                new ParashariShadbalaCalculator(c, rel, nat, sky), av,
                new BlendedCharaKarakaCalculator(), new ParashariVimshottariCalculator(year),
                new ParashariYogaCalculator(c), new ParashariTransitCalculator(charts, av),
                new SwissEphTithiPraveshCalculator(year), new SwissEphSadeSatiCalculator());
    }

    /** Project conventions (Lahiri, whole-sign, mean node, ...). */
    public static Parashari standard() {
        return create(Conventions.PROJECT);
    }
}
