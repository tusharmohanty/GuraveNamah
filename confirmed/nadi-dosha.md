# Nadi dosha of a couple

Confirmed 2026-12-14, for the couple only. The effect on children is to be codified later.

## Rule
1. Each partner's nadi is that of their janma nakshatra: the nakshatra of the Moon at birth (`nakshatras.md`).
2. Different nadis: the couple is balanced.
3. The same nadi: an imbalance, Naga Nadi dosha. Who dominates, and the effect on the couple, follow from the nadi they
   share:

<!-- ConfirmedNadiDoshaTest reads this table. -->
| Shared nadi | Who dominates | Effect on the couple |
|---|---|---|
| Adya | Husband | great financial strain; constant shortages |
| Madhya | Contested | serious adjustment problems; a constant need for space; each feels complete without the other |
| Antya | Wife | heavy waste; whimsical attitudes |

"Contested" means that neither dominates: the struggle for control goes on.

## Sources
- Sanjay Rath, *Brihat Nakshatra* (ed. Chistabo, 2014), chapter "Nakshatra Mandala", "Naga Nadi", p. 15. What he says of
  children runs on to p. 16.
- He writes *Adi* for Adya. The nadis he gives for the 12 nakshatras in his examples agree with `nakshatras.md`.

## Encoding
- `NadiMatch` is the canonical result, from two charts or two nakshatras: each partner's nakshatra and nadi, balanced or
  not, who dominates, and the effects as codes (`NadiEffect`, which also holds the wording above). The table is in
  `NadiDoshaRules`.
- `GET /api/match/nadi` in `jyotish-web` returns it as JSON, with the source (`Citation`).

## Left unchanged
- **Scoring:** no score uses it. It is a yes or no with its effect, not points out of 36.

## Not confirmed
- **Children**, in the same passage: which children are affected for each shared nadi, and what changes when a child's own
  nadi is the same as the parents' or different.
- **The lagna nakshatras in one nadi:** normally no flaw, but said to act when Rahu and Ketu lie on the 1st and 7th in both
  charts, or in kala sarpa and allied yogas.
- **Exceptions that cancel the dosha:** the passage names none, so none are applied.
