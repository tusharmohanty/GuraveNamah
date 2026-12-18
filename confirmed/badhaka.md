# Badhaka: the obstructing sign

Confirmed 2026-12-14.

## Rule
1. From a movable sign the badhaka is the 11th sign, from a fixed sign the 9th, from a dual sign the 7th, counted inclusively.
2. It is read from the lagna, and in the same way from any other sign, such as that of a house.

<!-- ConfirmedBadhakaTest reads this table. -->
| Lagna | Badhaka | Dispositor |
|---|---|---|
| Aries | Aquarius | Saturn |
| Taurus | Capricorn | Saturn |
| Gemini | Sagittarius | Jupiter |
| Cancer | Taurus | Venus |
| Leo | Aries | Mars |
| Virgo | Pisces | Jupiter |
| Libra | Leo | Sun |
| Scorpio | Cancer | Moon |
| Sagittarius | Gemini | Mercury |
| Capricorn | Scorpio | Mars |
| Aquarius | Libra | Venus |
| Pisces | Virgo | Mercury |

3. Only the sign is the rule. Its dispositor, the planets in it and the place of its dispositor follow from the chart.

## Sources
- Sanjay Rath, *Brihat Nakshatra* (ed. Chistabo, 2014): the rule on p. 23, note 11; the twelve signs in Table 18, p. 44.
  He reads it from a house as well (pp. 52, 111).

## Encoding
- `Rashi.badhaka()`. For a chart `c`: the sign is `c.lagnaRashi().badhaka()`, its dispositor that sign's `lord()`, the planets
  in it `c.bhava(c.houseOf(sign)).occupants()`, and the dispositor's house `c.houseOf(sign.lord())`.
- The lords are those of `lordship.md`; there is no second list here. Table 18 also names Rahu for Aquarius and Ketu for
  Scorpio, as that file does. It does not name that file's other two co-lords, the Moon for Taurus and Rahu for Virgo.

## Left unchanged
- **Scoring:** no score uses it.

## Not confirmed
- **What the badhaka does:** the effect of planets in it, of its dispositor, and of their dashas.
- **The 8th sign of Table 18** (*ashtama*, by the Vriddha count), which is often not the 8th house.
