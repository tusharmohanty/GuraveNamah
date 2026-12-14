# Dignities of Rahu and Ketu

Confirmed 2026-12-06: Rahu's signs follow Pandit Sanjay Rath. Ketu's exaltation follows BPHS and SC, and his
moolatrikona follows Rath.

<!-- ConfirmedRulesTest reads this table. -->
| Graha | Exalted | Debilitated | Moolatrikona | Own sign |
|---|---|---|---|---|
| Rahu | Gemini | Sagittarius | Virgo | Aquarius, Virgo |
| Ketu | Scorpio | Taurus | Pisces | Scorpio |

- Each dignity covers the whole sign.
- The order of checking is exaltation, then debilitation, then moolatrikona, then own sign. So Ketu in Scorpio is
  exalted, and Rahu in Virgo is in his moolatrikona.
- The two nodes' exaltations are not opposite signs (Gemini and Scorpio).

## Sources
- **Rahu:**
  - `[Rath: Svarbhānu I, 7, 21]`: exalted in Gemini, moolatrikona in Virgo, own sign Aquarius, debilitated in
    Sagittarius. These are the natural 3rd, 6th and 11th signs.
  - Sarbani Rath calls Rahu in Gemini exalted (`[Rath: Rahupati, 8]`).
  - Virgo as an own sign: see `lordship.md`.
- **Ketu:**
  - BPHS 47.34–39 (both translations) and SC 16.1 (Bhasin p. 328): exalted in Scorpio.
  - BPHS 47.34–39: own sign Scorpio.
  - Rath implies the moolatrikona is Pisces (`[Rath: Svarbhānu I, 25]`: the nodes exchanging moolatrikonas).
- **Set aside:**
  - for Rahu: BPHS 47.34–39 (exalted in Taurus, moolatrikona Gemini) and SC 16.1 (exalted in Taurus, moolatrikona
    Aquarius);
  - for Ketu: the moolatrikona in Sagittarius (BPHS) and Leo (SC 16.2).

## Encoding
- `Conventions.PROJECT` uses `NodeExaltation.GEMINI_SCORPIO`.
- `DignityRules.exaltation` and `DignityRules.moolatrikona(g, conventions)` give the signs above.
- The own signs come from `Rashi.lords()` (`lordship.md`).
- The classical alternative stays available as `NodeExaltation.TAURUS_SCORPIO`: Rahu in Taurus, Ketu in Scorpio, no
  moolatrikona.

## Not confirmed
- **Rahu's debility "for longevity" in Scorpio** (`[Rath: Svarbhānu I, 7]`).
- **Ketu as a lord of Pisces:** his moolatrikona sign. BPHS's "some sages" give it; Rahu's counterpart (Virgo) is
  confirmed.
- **Rath's "exalted Ketu"** in an Aries-lagna D6 (`[Rath: Svarbhānu II, 52:06]`): the sign isn't on a captured slide.
