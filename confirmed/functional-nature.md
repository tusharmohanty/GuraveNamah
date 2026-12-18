# Natural and functional nature

Confirmed 2026-12-06.

## Rule
Every graha has two natures, kept side by side. Neither replaces the other.
1. **Natural nature**, the same in every chart: Jupiter and Venus are benefics; the Sun, Mars, Saturn, Rahu and Ketu
   are malefics. The Moon and Mercury depend on the chart: the Moon on its brightness, Mercury on its company.
2. **Functional nature**, set by the lagna through the houses a graha rules (BPHS ch. 34). Each lagna has its own
   functional benefics and malefics. A yogakaraka is a functional benefic.

A natural benefic can be a functional malefic, and a natural malefic a functional benefic.

3. **The yogakaraka modifies the natural axis** (Tushar, 2026-12-04; confirmed for Libra's Saturn 2026-12-06).
   Wherever the model applies a graha's nature, a yogakaraka counts as a benefic:
   - the API's `natural` field;
   - the activation heat;
   - the influence of a graha joining or aspecting another;
   - kartari.

   Saturn is classically a natural malefic (BPHS 34.8–10), but for Libra the model treats him as a benefic.

<!-- ConfirmedRulesTest reads this table. "In the model" is the nature the model applies (rule 3). -->
| Lagna | Graha | Natural | Functional | In the model |
|---|---|---|---|---|
| Libra | Jupiter | benefic | malefic | benefic |
| Libra | Saturn | malefic | benefic | benefic |
| Libra | Venus | benefic | benefic | benefic |

- Jupiter for Libra rules the 3rd and 6th.
- Saturn for Libra rules the 4th and 5th: the yogakaraka.
- Venus for Libra rules the 1st and 8th: the lagna lord (confirmed 2026-12-06).

## The lagna lord
Confirmed 2026-12-06 for Libra: the lagna lord is a functional benefic. Venus is Libra's lagna lord, so she is a
functional benefic, though she also rules the 8th.

## Sources
- BPHS 34.33–34: for a Libra lagna, Jupiter, the Sun and Mars are malefics, and Saturn and Mercury benefics.
- BPHS 34.2–7, the general rules:
  - the lagna lord is "specially auspicious", the lagna being both a kendra and a kona;
  - an 8th lord who also owns a kona gives auspicious effects.
- Set aside: BPHS 34.33–34 calls Venus neutral for a Libra lagna.

## Encoding
- Natural nature: `ParashariNaturalNatureCalculator`.
- Functional nature: `FunctionalNatureRules.verdict`, used by `ParashariLordshipCalculator` and `FiveLayerScorer`.
  It takes the owner's confirmed verdict where there is one (Libra's Venus), else the per-lagna verses of BPHS
  ch. 34 (`stated`), else the general rules of vv. 1–17.
- `NatalReading` keeps the two apart. Its natural axis is `FiveLayerScorer.sign`: +1 for a natural benefic or a
  yogakaraka, −1 otherwise (rule 3).
- The activation heat combines the two with equal weights, −(0.5 natural + 0.5 functional). The weights belong to the
  model, not to this rule. Saturn for Libra: −(0.5 + 0.5) = −1, fully cool.

## Not confirmed
- The rows of the BPHS ch. 34 table for the other lagnas, as encoded.
- **The lagna lord as a functional benefic for every lagna.** BPHS 34.2–7 gives the same reason for all of them.
  The per-lagna verses disagree for four lagnas:
  - Aries: Mars, neutral (vv. 19–22);
  - Taurus: Venus, malefic (vv. 23–24);
  - Scorpio: Mars, neutral (vv. 35–36);
  - Sagittarius: Jupiter, neutral (vv. 37–38).
- Which nature a classical dasha verse means when it says "benefic" or "malefic". Until settled, the ledger reads such
  verses on both axes.
