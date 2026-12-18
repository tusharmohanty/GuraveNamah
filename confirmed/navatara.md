# Navatara: the nine taras and their count

Confirmed 2026-12-14: the nine taras with their meanings, and how they are counted. What a planet's tara does in a chart
or a dasha is not confirmed yet. Between relatives: `relatives-tara.md`.

## Rule
1. The 27 nakshatras are counted from a starting nakshatra in three groups (cycles) of nine. Each nakshatra of a group is
   a tara:

<!-- ConfirmedNavataraTest reads this table. -->
| No. | Tara | Stands for |
|---|---|---|
| 1 | Janma | the self, well-being and life |
| 2 | Sampat | wealth, gain and prosperity |
| 3 | Vipat | misfortune, obstacles and hindrances |
| 4 | Kshema | ease, security and protection, freedom from disease |
| 5 | Pratyari | an enemy who is an equal match, and the suffering they inflict |
| 6 | Sadhaka | skill, accomplishment and supporters |
| 7 | Vadha | destruction and death |
| 8 | Mitra | friends, spouse and associates, agreements |
| 9 | Atimitra | friendship beyond the ordinary, a spiritual bond |

2. The start gives the count its name: the Moon's nakshatra at birth gives the **janma navatara**, the lagna's nakshatra
   the **lagna navatara**, and Ashwini the **natural navatara**.
3. The three nakshatras of a tara share one Vimshottari lord, so in any count each of the nine planets rules exactly one
   tara.

## Sources
- Sanjay Rath, *Brihat Nakshatra*, "Navatara Cakra", pp. 39–41. His tables of the natural navatara (Table 16) and of a
  count from Purva Phalguni (Table 17) are tests.
- Other names: *Vipata* for Vipat, *Naidhana* for Vadha (both his). He writes *Parama Mitra* once; it is taken as Atimitra.

## Encoding
- `Tara` and `Navatara` in `jyotish-reference`. Only the starting nakshatra is kept; the rest is counted.
- `Chart.janmaNavatara()` and `Chart.lagnaNavatara()` in `jyotish-core`.

## Left unchanged
- **Scoring:** no score uses the taras.

## Not confirmed
- **Lagna or Moon:** he advises reading the stronger of the two, judged by planets in quadrants to each. No measure is
  given, so the code offers both counts and picks neither.
- **The month and year navatara:** counted from the chart of the new moon's end, for mundane use.
- **Readings:** results in a planet's dasha, harm from the lord of Pratyari or Vadha, transits over a tara.
