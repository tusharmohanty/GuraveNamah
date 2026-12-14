# Dignity is strength

Confirmed 2026-12-06; the grading confirmed the same day.

## Rule
1. Exaltation, moolatrikona and own sign are about **strength** only: how strongly a graha gives its results.
2. Whether a graha is a benefic, and whether its results are good, is a **separate rule**, not decided by its dignity
   (see `functional-nature.md`).
3. The house it occupies, and the houses it rules, decide what its results concern.
4. The strength is graded by BPHS's own points:

<!-- ConfirmedRulesTest reads this table. -->
| Dignity | Points | Source |
|---|---|---|
| Exalted | 60 | BPHS 27.1: uchcha bala at its peak |
| Moolatrikona | 45 | BPHS 27.2–4: saptavargaja bala |
| Own sign | 30 | BPHS 27.2–4: saptavargaja bala |

Example: Rahu in its moolatrikona (Virgo) in the 12th is a strong Rahu, giving strong results of the 12th (and of the
5th, which he co-rules). Whether those results are good is for the separate rule.

## Sources
- BPHS 27.1–4 (second translation): the points above.
- Phaladeepika 20.4 and following: the dasha of a strong planet gives the results of the house it owns.
- BPHS 57.16–18: Ketu gives evil results in Saturn's dasha "even if" he is exalted or in his own sign.
- SC on the 12th house, vv. 28–30 (Bhasin p. 216): an exalted 12th lord gives the 12th's own good things (a fine bed,
  the pleasure of sleep).
- Against: SC p. 224, v. 23, with Bhasin's note: the 10th lord in the 8th, but in an exalted navamsha, works to the
  native's advantage. Strength can outweigh a bad house.

## Encoding
- **Strength of a dasha lord** (`DashaTransitActivation.strength`):
  - 1, plus 0.25 if vargottama, plus 0.25 × its birth-chart dignity's points ÷ 60.
  - So exalted 1.25, moolatrikona 1.1875, own sign 1.125, and the vargottama quarter adds on top.
  - The ratios between the dignities are BPHS's. The 0.25 is the model's existing vargottama boost: full exaltation
    is set equal to it.
  - It scales everything the lord lights in its period, BPHS's verses for the antardasha included.
- **A good BPHS antardasha verse that holds only on the lord's dignity** (`AntardashaRules.onDignityAlone`):
  - Dignity means exalted, moolatrikona or own sign, in the birth chart or the navamsa.
  - It still lights the houses it names.
  - Its direction is the lord's own nature (`NatalReading.heat`), not BPHS's good tone (`verseTone`).
  - For example, BPHS 56.72–75 and 57.65–67 for Rahu in Virgo.
- **Tests:** `ConfirmedRulesTest` checks the points against the table; `ActivationTest` and `AntardashaRulesTest`
  check the strength and the tone.

## Not confirmed
- **Debilitation, and a friend's or enemy's sign:** BPHS gives these points too. Uchcha bala falls to 0 at
  debilitation; saptavargaja gives a friend's sign 15 and an enemy's 4. The model gives them none: they neither add
  strength nor take it away.
- **Exaltation by degree:** BPHS 27.1 grades uchcha bala by the distance from the deep debilitation point. The model
  gives the whole exaltation sign 60.
- **Dignity in the other vargas:** the strength counts the birth chart only. The navamsa counts through vargottama.
