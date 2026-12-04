# Java architecture

Two Maven modules. The root `pom.xml` builds both (run `ephemeris-service/native/build.sh` first).

| Module | Role |
|---|---|
| `ephemeris-service` | Engine: the Swiss Ephemeris through JNI, raw sidereal positions, and the `/chart` REST endpoint |
| `jyotish-core` | Parashari domain: beans, BPHS rule tables, calculator interfaces and their implementations |

`jyotish-core` depends on `ephemeris-service` in one place only, `SwissEphChartBuilder`. Everything else works
on `Chart` objects, so rules can be tested on hand-made charts without the native library.

## Packages

```mermaid
flowchart TB
  subgraph core["jyotish-core: guravenamah.jyotish"]
    P["Parashari<br/><i>wires calculators for a set of Conventions</i>"]
    subgraph model["model: beans (immutable)"]
      M1["Graha, Rashi, Nakshatra, Varga<br/><i>enums</i>"]
      M2["Longitude, BirthData, GrahaPosition,<br/>Bhava, Chart, VargaChart"]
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

## What is implemented

| Question | Implementation | Source |
|---|---|---|
| Positions, lagna, houses | `SwissEphChartBuilder` + `Chart` (whole-sign) | Swiss Ephemeris, Lahiri, mean node |
| Graha drishti, with quarter strengths and special aspects | `ParashariAspectCalculator` | BPHS ch. 26 vv. 3–4 |
| Natural, temporary, compound friendship | `ParashariRelationshipCalculator` | BPHS ch. 3 v. 55 |
| Exaltation, moolatrikona, own sign, friendship dignity | `ParashariDignityCalculator` | BPHS ch. 3 vv. 49–54 |
| House roles, yogakaraka, maraka, functional nature | `ParashariLordshipCalculator` | BPHS ch. 34 (per-lagna verses first, general rules where silent) |
| All 16 vargas (D1–D60, D30 unequal) | `ParashariVargaCalculator` | BPHS ch. 6 |
| Natural benefic/malefic (bright Moon, Mercury by company) | `ParashariNaturalNatureCalculator` | BPHS 34.8–10, ch. 3 |
| Neecha bhanga NB1–NB6, flags NB7–NB9 | `ParashariNeechaBhangaCalculator` | Phaladeepika 7.26–30 |
| Combustion, kartari, marana karaka sthana, kendradhipati dosha, grahana dosha (Sun or Moon with Rahu or Ketu; same sign by default, degree orb via `Conventions.grahanaOrb`), retrograde | `ParashariAfflictionCalculator` | BPHS 7.28–29, 80.42, 34.2–10; Jataka Parijata 17.34–36; grahana is a later-text condition, not a named BPHS dosha [VARIANT] |

## Next layers

Each gets its own package, interface and Parashari implementation, following the rulebook and the Planet
Strength Model:

* `calc` additions: `SphutaDrishtiCalculator` (degree-based aspects), `CharaKarakaCalculator`
* `strength`: `ShadbalaCalculator`, `AshtakavargaCalculator`, `VimshopakaCalculator`
* `dasha`: `VimshottariCalculator`
* `scoring`: the five-layer planet and house model
* REST: an `/analysis` endpoint that returns the chart with these layers attached
