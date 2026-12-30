# Confirmed rules

The rules and conventions the project owner has confirmed. The code encodes these files, and tests check the code
against them: if a file and the code disagree, the build fails.

A rule enters this folder only once it is confirmed, with the date. Until then it is a proposal: in the docs,
the code's [VARIANT] notes, or the owner's local notes. Proposals cite their sources but are not binding.

Each entry gives:
- the rule;
- its sources, cited by chapter and verse (texts are not quoted at length; the repository is public);
- the date it was confirmed;
- what it changes in the code;
- what it deliberately leaves unchanged.

Only general rules go here. Birth data and life events never do.

Source tags:
- **BPHS**, **Phaladeepika**, **SC** (Sarvartha Chintamani): the classical texts;
- **Rath**: Pandit Sanjay Rath's lectures and books, a separate source;
- **Commentary**: common practice, not a text's words.

| File | Topic | Encoded in | Checked by |
|---|---|---|---|
| [lordship.md](lordship.md) | Lords of the signs, with the Moon (Taurus), Rahu (Aquarius, Virgo) and Ketu (Scorpio) as co-lords | `Rashi.lords()`, `Chart.housesOwnedBy`, `ParashariDignityCalculator` | `ConfirmedRulesTest` |
| [badhaka.md](badhaka.md) | The badhaka (obstructing) sign from any lagna or sign | `Rashi.badhaka` (module `jyotish-reference`) | `ConfirmedBadhakaTest` |
| [rashi-nature.md](rashi-nature.md) | Each sign's symbol, nature, weaknesses, significations, and rules and remedies, from Rath's lecture on the rashis (what they bring in a chart not yet) | `RashiNature`, `Rashi.nature()` (module `jyotish-reference`) | `ConfirmedRashiNatureTest` |
| [body-parts.md](body-parts.md) | Limbs from the house list (Phaladeepika 1.4); drekkana thirds (BPHS 12.12–14) only for left and right | Not encoded yet; applied in the event ledger | — |
| [functional-nature.md](functional-nature.md) | Natural and functional nature kept apart (e.g. for Libra: Jupiter benefic/malefic); a yogakaraka counts as a benefic in the model (Libra's Saturn); Libra's lagna lord Venus a functional benefic | `ParashariNaturalNatureCalculator`, `FunctionalNatureRules.verdict`, `NatalReading`, `FiveLayerScorer` | `ConfirmedRulesTest` |
| [node-dignities.md](node-dignities.md) | Rahu exalted in Gemini, moolatrikona Virgo; Ketu exalted in Scorpio, moolatrikona Pisces | `Conventions.PROJECT`, `DignityRules`, `ParashariDignityCalculator` | `ConfirmedRulesTest` |
| [dignity-and-strength.md](dignity-and-strength.md) | Exaltation, moolatrikona and own sign are strength only (BPHS points 60, 45, 30); benefic or not is a separate rule | `DashaTransitActivation.strength`, `AntardashaRules.onDignityAlone` | `ConfirmedRulesTest`, `ActivationTest`, `AntardashaRulesTest` |
| [aspects.md](aspects.md) | Rahu and Ketu aspect the 5th, 7th and 9th | `Conventions.PROJECT`, `AspectRules` | `ConfirmedRulesTest` |
| [nakshatras.md](nakshatras.md) | The 27 nakshatras in order, with their lords, nadis, tattvas, pada aims, the twelve vargottama padas and the 24 Pushkara navamsas | `Nakshatra`, `Pada` (module `jyotish-reference`); `pada.PadaReading` | `ConfirmedNakshatrasTest`, `NakshatraTest`, `PadaReadingTest` |
| [gandanta.md](gandanta.md) | Nakshatra gandanta: 26'40" either side of the three water-to-fire junctions (BPHS 92.3; what it brings not yet) | `Gandanta`, `Longitude.gandanta` (module `jyotish-reference`); `pada.PadaReading` | `ConfirmedGandantaTest`, `GandantaTest`, `PadaReadingTest` |
| [navatara.md](navatara.md) | The nine taras, their meanings and their count from the Moon's or the lagna's nakshatra (readings not yet) | `Tara`, `Navatara` (module `jyotish-reference`); `Chart.janmaNavatara`, `lagnaNavatara` | `ConfirmedNavataraTest`, `NavataraTest`, `ChartNavataraTest` |
| [special-nakshatras.md](special-nakshatras.md) | The ten special nakshatras, counted through 28 stars from the lagna's and the Moon's, with their lords and significators; the father's by 27 (what they bring not yet) | `Star`, `Abhijit`, `SpecialNakshatra`, `SpecialNakshatras` (module `jyotish-reference`); `special.SpecialReading` | `ConfirmedSpecialNakshatrasTest`, `SpecialNakshatrasTest`, `ChartSpecialNakshatrasTest` |
| [relatives-tara.md](relatives-tara.md) | What each member of a family is to every other, by the tara between their janma nakshatras | `matching`: `FamilyTaras`, `TaraRelation`, `RelativesTaraRules` | `ConfirmedRelativesTaraTest`, `FamilyTarasTest` |
| [nadi-dosha.md](nadi-dosha.md) | A couple with both janma nakshatras in one nadi: who dominates and the effect on them (children not yet) | `matching`: `NadiMatch`, `NadiEffect`, `NadiDoshaRules` | `ConfirmedNadiDoshaTest`, `NadiMatchTest` |
| [dasha-year.md](dasha-year.md) | Dasha years counted by the Sun's return to its place at birth | `SolarYear`, `ParashariVimshottariCalculator` | `VimshottariTest` |
| [vara-hora.md](vara-hora.md) | The speed order, the weekday lords and the lord of every hora; the day and hora counted from sunrise, its 24 horas equal parts of sunrise to sunrise (what they bring not yet) | `Graha.BY_SPEED`, `Vara` (module `jyotish-reference`); `vara.VaraHora`; Shadbala's vara and hora bala | `ConfirmedVaraHoraTest`, `VaraTest`, `VaraHoraTest`, `ShadbalaTest` |
| [tithi-pravesh.md](tithi-pravesh.md) | The yearly return of the birth tithi with the Sun in its birth sign, and which return is taken when there are two or none, and the ruler of the year (what it brings not yet); the remedy for the day, the same for everyone; what each weekday says of the year | `Tithi`, `Offering`, `Vara.year` (module `jyotish-reference`); `pravesh`: `TithiPravesh`, `YearReading`, `DayLord`, `Ruler`; `SwissEphTithiPraveshCalculator` | `ConfirmedTithiPraveshTest`, `TithiPraveshTest` |
| [house-significations.md](house-significations.md) | What each house signifies, several things each, as Rath uses them in his Tithi Pravesh lectures; each house's lord, where it sits and its dignity, shown and not scored | `House` (module `jyotish-reference`); `house.HouseReading` | `ConfirmedHousesTest`, `HouseReadingTest` |
| [rashi-drishti.md](rashi-drishti.md) | The aspects of the signs, which a planet in the sign casts too (BPHS 8.1–5); shown, not scored | `Rashi.aspects` (module `jyotish-reference`); `drishti.DrishtiReading` | `ConfirmedRashiDrishtiTest` |
| [education.md](education.md) | Study, a degree included, from the 5th house; the 9th is not study | `AntardashaRules.Theme.LEARNING` | `AntardashaRulesTest` |
