# Java architecture

The root `pom.xml` builds every module (run `ephemeris-service/native/build.sh` first).

| Module | Role |
|---|---|
| `jyotish-reference` | The one reference for `Graha`, `Rashi`, `Nakshatra` and `Pada`: names, lords, nadis, tattvas, pada aims, vargottama and Pushkara padas, the gandanta zones, the navatara count, the 28 stars with Abhijit for the special nakshatras, each sign's nature as Rath describes it (`RashiNature`), and the weekdays with the lords of the day and of every hora (`Vara`, `Graha.BY_SPEED`). Depends on nothing |
| `ephemeris-service` | Engine: the Swiss Ephemeris through JNI, raw sidereal positions, and the `/chart` REST endpoint |
| `jyotish-core` | Parashari domain: beans, BPHS rule tables, calculator interfaces and their implementations |
| `jyotish-web` | Presentation only: the heat viewer page and its REST endpoints |

## Layers

No business logic in the web layer. `jyotish-web` asks `activation.ChartReader` for finished answers and formats them;
it applies no rule, weight or threshold, in Java or in the page's JavaScript. If the page needs to show something new,
jyotish-core works it out and the REST answer carries it. `PresentationOnlyTest` in `jyotish-web` checks this.

Planets, signs and nakshatras are always these constants. Written names are only for input (`Graha.find`,
`Nakshatra.find`) and display. The module uses the package `guravenamah.jyotish.model`, shared with `jyotish-core`.

`jyotish-core` uses the engine only in `SwissEphChartBuilder` and `SwissEphSkyCalculator`. Everything else works
on `Chart` objects, so rules can be tested on hand-made charts without the native library.

## Packages

```mermaid
flowchart TB
  subgraph core["jyotish-core: guravenamah.jyotish"]
    P["Parashari<br/><i>wires calculators for a set of Conventions</i>"]
    subgraph model["model: beans (immutable)"]
      M1["Varga<br/><i>enum</i>"]
      M2["BirthData, GrahaPosition,<br/>Bhava, Chart, VargaChart"]
      M3["Aspect, Dignity, Relationship, Lordship,<br/>NeechaBhanga, Afflictions"]
      M4["Conventions<br/><i>open BPHS choices, fixed per project</i>"]
    end
    subgraph rules["rules: BPHS data tables"]
      R1["DignityRules · FriendshipRules · AspectRules<br/>FunctionalNatureRules · AfflictionRules"]
    end
    subgraph calc["calc: interfaces"]
      C1["ChartBuilder · AspectCalculator · RelationshipCalculator<br/>DignityCalculator · LordshipCalculator · VargaCalculator<br/>NaturalNatureCalculator · NeechaBhangaCalculator · AfflictionCalculator"]
    end
    subgraph impl["calc.impl: implementations"]
      I1["SwissEphChartBuilder"]
      I2["ParashariAspectCalculator · ParashariRelationshipCalculator<br/>ParashariDignityCalculator · ParashariLordshipCalculator<br/>ParashariVargaCalculator · ParashariNaturalNatureCalculator<br/>ParashariNeechaBhangaCalculator · ParashariAfflictionCalculator"]
    end
  end
  subgraph ref["jyotish-reference: guravenamah.jyotish.model"]
    F1["Graha, Rashi, Nakshatra, Nadi, Tattva, Tara, Purushartha, Gandanta, Vara, Tithi<br/><i>enums</i>"]
    F2["Longitude, Pada"]
  end
  subgraph eph["ephemeris-service: guravenamah.ephemeris"]
    E1["ChartCalculator · SwissEph (JNI) · ChartServer (REST)"]
  end
  P --> calc
  P --> impl
  impl -.implements.-> calc
  impl --> rules
  impl --> model
  calc --> model
  rules --> model
  I1 --> E1
  model --> ref
  eph --> ref
```

Rules of thumb:

* **model** holds data only. No calculation beyond simple derived values (a longitude's sign, a house's
  kendra flag). Beans are records or immutable classes.
* **rules** holds BPHS tables as data, each with its chapter and verse, separate from the code that uses
  them. Where commentators differ the choice goes through `Conventions`, never a hard-coded guess.
* **calc** holds one interface per question ("what does this graha aspect?"). Callers depend on these.
* **calc.impl** holds the Parashari answers. A Jaimini or KP variant would be another implementation of the
  same interface.
* **Parashari** is the only place that picks implementations. Later layers ask it for calculators.

## Core classes

```mermaid
classDiagram
  direction LR
  class Chart {
    BirthData birthData
    double ayanamsa
    Longitude lagna
    Map~Graha,GrahaPosition~ positions
    List~Bhava~ bhavas
    houseOf(Graha) int
    housesOwnedBy(Graha) List~Integer~
  }
  class GrahaPosition {
    Graha graha
    Longitude longitude
    double speed
    retrograde() boolean
  }
  class Longitude {
    double degrees
    rashi() Rashi
    degreeInSign() double
    nakshatra() Nakshatra
    pada() int
    nakshatraPada() Pada
    gandanta() Optional~Gandanta~
  }
  class Nakshatra {
    Graha lord
    Nadi nadi
    padas() List~Pada~
  }
  class Pada {
    Nakshatra nakshatra
    int number
    aim() Purushartha
    navamsa() Rashi
    numberInSign() int
    vargottama() boolean
    pushkara() boolean
  }
  class Bhava {
    int number
    Rashi rashi
    List~Graha~ occupants
    lord() Graha
    isKendra() isTrikona() isDusthana()
  }
  class Aspect {
    Graha from
    int house
    double strength
    boolean special
  }
  class Lordship {
    Graha graha
    List~Integer~ houses
    Set~Role~ roles
    FunctionalNature nature
  }
  Chart "1" --> "9" GrahaPosition
  Chart "1" --> "12" Bhava
  GrahaPosition --> Longitude
  Longitude ..> Pada
  Nakshatra "1" --> "4" Pada
  Chart --> Longitude : lagna

  class ChartBuilder { <<interface>> build(BirthData) Chart }
  class AspectCalculator { <<interface>> aspectsCastBy(Chart, Graha) aspectsOnHouse(Chart, int) }
  class DignityCalculator { <<interface>> dignity(Chart, Graha) Dignity }
  class LordshipCalculator { <<interface>> lordship(Chart, Graha) Lordship }
  class RelationshipCalculator { <<interface>> natural() temporary() compound() }
  class VargaCalculator { <<interface>> varga(Chart, Varga) VargaChart }
  AspectCalculator ..> Aspect
  LordshipCalculator ..> Lordship
  DignityCalculator ..> RelationshipCalculator : uses compound friendship
```

## Core and interpretation

The app has two parts, and they are kept apart (the owner's rule, 2026-12-30).

* **Core** is canonical: positions, houses, dignities, drishti, vargas, dashas, strengths. It says what is in the chart.
* **Interpretation** is what a teacher or a book says about it: significations, readings, remedies. It comes from the owner's
  collections, and each statement is qualified by its source: a `Citation` that travels through REST and is shown on the page.
  Where sources differ they stay side by side, each under its own name.

The dasha and transit heat is neither: it is this project's own scoring, marked [Invented], and the page says so.

## What is implemented

| Question | Implementation | Source |
|---|---|---|
| Positions, lagna, houses | `SwissEphChartBuilder` + `Chart` (whole-sign) | Swiss Ephemeris, Lahiri, mean node |
| Graha drishti, with quarter strengths and special aspects | `ParashariAspectCalculator` | BPHS ch. 26 vv. 3–4 |
| Rashi drishti, the aspects of the signs | `Rashi.aspects`, `drishti.DrishtiReading` | BPHS ch. 8 vv. 1–5; confirmed/rashi-drishti.md |
| Natural, temporary, compound friendship | `ParashariRelationshipCalculator` | BPHS ch. 3 v. 55 |
| Exaltation, moolatrikona, own sign, friendship dignity | `ParashariDignityCalculator` | BPHS ch. 3 vv. 49–54 |
| House roles, yogakaraka, maraka, functional nature | `ParashariLordshipCalculator` | BPHS ch. 34 (per-lagna verses first, general rules where silent) |
| All 16 vargas (D1–D60, D30 unequal) | `ParashariVargaCalculator` | BPHS ch. 6 |
| Rahu and Ketu aspects (`Conventions.nodeAspects`: none per BPHS ch. 26, 7th only, or 5th/7th/9th [default]) | `AspectRules` | BPHS ch. 26 gives none; the others are later practice [VARIANT] |
| Natural benefic/malefic (bright Moon by `Conventions.brightMoon`: waxing, Ashtami to Ashtami, or more than 72° from the Sun [default]; Mercury by company) | `ParashariNaturalNatureCalculator` | BPHS 3.10–11, 34.8–10; the two alternatives are common practice [CHECK] |
| Neecha bhanga NB1–NB6, flags NB7–NB9 | `ParashariNeechaBhangaCalculator` | Phaladeepika 7.26–30 |
| Combustion, kartari (full, and partial with one side only), marana karaka sthana, kendradhipati dosha, grahana dosha (Sun or Moon with Rahu or Ketu; same sign by default, degree orb via `Conventions.grahanaOrb`), retrograde. Kartari judges the hemming planets by natural nature (default) or by functional nature for the lagna (`Conventions.kartariNature`) | `ParashariAfflictionCalculator` | BPHS 7.28–29, 80.42, 34.2–10; Jataka Parijata 17.34–36; grahana is a later-text condition, not a named BPHS dosha [VARIANT]; functional kartari is later practice [VARIANT] |
| Sky facts: sunrise, sunset, local noon, declinations, mean longitudes | `SwissEphSkyCalculator` → `Sky` | Swiss Ephemeris (upper limb, refraction); Meeus table 31.A |
| Shadbala: sthana (uccha, saptavargaja, ojayugma, kendradi, drekkana), dig, kala (nathonnata, paksha, tribhaga, abda, masa, vara, hora, ayana, yuddha), chesta, naisargika, drik; ratio to the required minimum | `ParashariShadbalaCalculator` | BPHS ch. 27 with Santhanam's notes; sphuta drishti from ch. 26 (`SphutaDrishtiRules`) |
| Ashtakavarga: BAV for the seven grahas, SAV, trikona and ekadhipatya shodhana, rasi/graha/shodhya pinda | `ParashariAshtakavargaCalculator` | BPHS ch. 66–69 (rulebook "Ashtakavarga"); both-empty-unequal pair takes the smaller [VARIANT] |
| Chara karakas (blended: 8 candidates with Rahu reversed, 8 BPHS roles, tie merges Matru and Putra, fixed-karaka fallback) and karakamsa | `BlendedCharaKarakaCalculator` | BPHS ch. 32–33, Jaimini 1.1.11–19; the blend is Tushar's convention |
| Vimshottari dasha: balance at birth, mahadashas, antardashas, pratyantardashas, running period at any date | `ParashariVimshottariCalculator` | BPHS ch. 46 vv. 12–16; the year is the Sun's return (`SolarYear`), confirmed/dasha-year.md [VARIANT] |
| Pancha Mahapurusha yogas (Ruchaka, Bhadra, Hamsa, Malavya, Sasa: own or exaltation sign in a kendra from the lagna; kendra from the Moon reported as a variant), vargottama grahas and lagna | `ParashariYogaCalculator` → `Yogas` | BPHS 75.1–2; Moon variant from Santhanam's note [VARIANT] |
| Transits (gochara): each graha's house from the natal lagna and Moon, its own BAV bindus and the SAV of the sign, natal grahas it is over (same sign, within 3°); sign ingresses and retrograde/direct stations between two instants, timed to a minute | `ParashariTransitCalculator` | Same ephemeris and conventions as the natal chart; the 3° orb is [Invented] |
| A couple compared by nadi: balanced, or who dominates and the effect on them when both janma nakshatras share a nadi | `matching.NadiMatch` | Rath, *Brihat Nakshatra*; confirmed/nadi-dosha.md |
| The special nakshatras, counted from the lagna's and the Moon's, with their lords, occupants and significators | `special.SpecialReading` | Rath, *Brihat Nakshatra*; confirmed/special-nakshatras.md |
| The lagna's and each graha's pada, whether it is vargottama or a Pushkara navamsa, and the gandanta it is in | `pada.PadaReading` | Patel, *Navamsa in Astrology* (both); BPHS ch. 92 (Santhanam), with Rath's ghatika; confirmed/nakshatras.md, confirmed/gandanta.md |
| A chart's Vedic day (vara), its date and its hora, counted from sunrise, with the lords of the day and the hora | `vara.VaraHora` | Rath, "Graha Names and Order"; confirmed/vara-hora.md |
| The birth panchanga: weekday, tithi, nakshatra, yoga, karana | `vara.Panchanga`; `NityaYoga`, `Karana` (module `jyotish-reference`) | The usual definitions [Commentary]; the yoga and karana are not confirmed yet |
| Sade Sati: Saturn's stays in the 12th, 1st and 2nd signs from the birth Moon, retrograde returns included | `SwissEphSadeSatiCalculator` → `life.SadeSati` | Common practice [Commentary]; not confirmed yet, and not scored |
| What ran in a stretch of life: antardashas, pratyantardashas (up to a month), the slow planets, Sade Sati | `life.SpanReading` | A listing of the results above; no rule of its own |
| What the planets carry, gathered for display | `strength.StrengthReading` | The calculators above |
| The Tithi Pravesh year at any date: when the birth tithi returned with the Sun in its birth sign, its chart for the birthplace, and the ruler of the year | `SwissEphTithiPraveshCalculator` → `pravesh.TithiPravesh`, `pravesh.YearReading`, `pravesh.DayLord`, `pravesh.Ruler`, `house.HouseReading` | Rath and Narasimha Rao, "Tithi Pravesha"; Rath, "Tithi Pravesh #5"; the choice between two returns is the owner's; confirmed/tithi-pravesh.md |
| Planet Strength Model, five layers: Nn, Ps, K; c, Sc, E; kt, φ, I; f, h, O, R per planet, and L, Q, V, T, C, Hs and house strength per house. Q averages occupants and full aspects only; a yogakaraka always counts as a benefic there and in kartari. Vargottama adds 0.1 to Ps; Mahapurusha yogas are recorded on the planet, not scored again | `scoring.FiveLayerScorer` | Model doc v2; every weight and reference is [Invented] until calibrated |

### Shadbala choices

BPHS leaves these open; each is marked [VARIANT] in the code.

* Sun's chesta bala is its ayana bala, the Moon's is its paksha bala, both undoubled.
* Drik bala: a quarter of (benefic minus malefic sphuta drishti), with Jupiter's and benefic Mercury's drishti
  counted in full (Raman). Sphuta drishti is capped at 60.
* Yuddha: Mars to Saturn within 1°. The planet with the higher total wins, and the difference moves from loser to victor.
* Saptavargaja: an exalted planet in a varga is scored by its relationship with the sign lord. Moolatrikona counts only in D1.
* Abda and masa lords come from Santhanam's ahargana (A = 65295 on 1 June 1984), dated by `vara.VaraHora`.
* Vara and hora lords come from `vara.VaraHora` (confirmed/vara-hora.md): the Vedic day runs sunrise to sunrise, and
  its 24 horas are equal parts of it, where Santhanam counts hours of 60 minutes from sunrise.

Checked against Santhanam: the uccha example (Sun Pisces 12°15′ → 50.75; the book prints 50.25), and the
1 June 1984 year, month and day lords (Jupiter, Venus, Venus). The New Delhi Adhana chart (17 Feb 1984) gives sunrise
1.4 minutes and sunset 3.2 minutes from the book's figures.

## Next layers

Each gets its own package, interface and Parashari implementation, following the rulebook and the Planet
Strength Model:

* `calc` additions: `SphutaDrishtiCalculator` (degree-based aspects)
* `strength`: `VimshopakaCalculator`
* `yoga`: Moon yogas sunapha, anapha, durudhara and kemadruma (BPHS ch. 37), then the other named yogas
* REST: an `/analysis` endpoint that returns the chart with these layers attached
