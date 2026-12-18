# Special nakshatras: ten places in the count of 28

Confirmed 2026-12-14: the ten places, the count of 28, the father's count of 27, and which planets are the significators.
What those planets bring is not confirmed yet.

## Rule
1. Ten places in the count from a starting nakshatra, itself counted as 1, have names of their own. The count goes through
   28 stars: the 27 nakshatras, with **Abhijit** between Uttara Ashadha and Shravana as the 22nd.
2. The father has a place of his own: the 19th counted through the 27 nakshatras, without Abhijit. It is written Adhana 27.

<!-- ConfirmedSpecialNakshatrasTest reads this table. -->
| No. | Name | Count of | Shows |
|---|---|---|---|
| 4 | Jati | 28 | one's community and way of life, and the future of the family |
| 7 | Naidhana | 28 | death, or suffering like it |
| 10 | Karma | 28 | work, office and duty to society |
| 12 | Desha | 28 | one's country, and the land one is fated to go to |
| 16 | Sanghatika | 28 | marriage, and associations of every kind |
| 18 | Samudayika | 28 | the sum of all one's karma, and who inherits it |
| 19 | Adhana | 28 | one's roots, and the teacher who kindles spiritual knowledge |
| 22 | Vainashika | 28 | destruction, which can bring spiritual realisation |
| 25 | Manasa | 28 | the mind: its driving thoughts, attitude and strength |
| 28 | Abhisheka | 28 | coronation: inheritance from elders, and a guru's blessing |
| 19 | Adhana 27 | 27 | the father and his fortunes |

3. They are counted from the lagna's nakshatra and from the Moon's, and both are read.
4. Each star has its Vimshottari lord. Abhijit's is the Sun, as Uttara Ashadha's is.
5. Abhijit lies over the last pada of Uttara Ashadha and the first fifteenth of Shravana, 6°40' to 10°53'20" Capricorn. A
   planet there is in Abhijit and in the nakshatra under it. A lagna or Moon there keeps that nakshatra as the start:
   Abhijit is never a birth star.
6. The **significators** of a place, who show its side of life, are:
   - the planets in its star;
   - if it is empty, the star's lord;
   - if that lord is Rahu or Ketu, the planets in the same sign as well.

   All who qualify count, with no order among them.

## Sources
- Sanjay Rath, *Brihat Nakshatra* (ed. Chistabo, 2014), "Special Nakshatra" and the book's tables of them, pp. 49–51, 113,
  232–240: the names and places, pp. 49–51; the father by 27 and the guru by 28, p. 113; the star and lord at every place from
  every start, pp. 232–240. All 280 rows of those tables follow the count of 28.
- Abhijit: its arc, pp. 6 and 232; its lord, p. 51; not a birth star, p. 225. He puts one and the same planet in Uttara Ashadha
  on p. 54 and in Abhijit on p. 121.
- The significators: a star with planets in it is read by them and not its lord, p. 53; an empty one by its lord, pp. 51–54;
  Ketu as lord with Saturn beside it, where Saturn gives its results, p. 51. A node that is the lord is read as itself too,
  pp. 53–54. He does not always keep to it: on pp. 54 and 121 he reads the lord of a star that has a planet in it.
- **Where he differs with himself:** p. 50 counts Karma by 27, and calls Naidhana the Vadha of the first navatara cycle,
  which is also a count of 27. The tables count both by 28, as p. 121 does for Karma, and they are followed here.

## Encoding
- `Star` (the 28), `Abhijit`, `SpecialNakshatra` and `SpecialNakshatras` in `jyotish-reference`. The 28 are the nakshatras of
  `nakshatras.md` with Abhijit put in; there is no second list.
- `special.SpecialReading` in `jyotish-core`: the whole result for a chart, from the lagna or from the Moon, with the
  significators and the `Basis` each was chosen on.
- `Chart.janmaSpecialNakshatras()`, `Chart.lagnaSpecialNakshatras()` and `Chart.occupants(Star)`, also in `jyotish-core`.
- `GET /api/special-nakshatras`, and the table of them on the page.

## Left unchanged
- **The navatara** and everything else counted by 27 (`navatara.md`). The Naidhana here is therefore not always the first
  cycle's Vadha: they differ when the start is one of Vishakha to Uttara Ashadha.
- **Scoring:** no score uses them.

## Not confirmed
- **What a significator brings:** by its house, sign, dignity and company, and which of several is the stronger.
- **Other relatives:** the mother from the 8th star, the spouse from Sanghatika, the spouse's father and mother from the 7th
  and 23rd (p. 50).
- **Timing** by the dashas of these planets and lords.
