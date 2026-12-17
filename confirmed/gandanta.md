# Gandanta: the knots between the water and fire nakshatras

Confirmed 2026-12-17: nakshatra gandanta is the last two ghatikas of Revati, Ashlesha and Jyeshtha and the first two
of Ashwini, Magha and Mula, counting a nakshatra as 60 ghatikas: 26'40" either side of each junction.

<!-- ConfirmedGandantaTest reads this table. -->
| Gandanta | Ends | Begins | From | To |
|---|---|---|---|---|
| Revati Ashwini | Revati | Ashwini | Pisces 29°33'20" | Aries 0°26'40" |
| Ashlesha Magha | Ashlesha | Magha | Cancer 29°33'20" | Leo 0°26'40" |
| Jyeshtha Mula | Jyeshtha | Mula | Scorpio 29°33'20" | Sagittarius 0°26'40" |

## Meaning
- Each junction is where a water sign ends and a fire sign begins, and there a nakshatra boundary falls on a sign
  boundary as well: 0° Aries, 0° Leo and 0° Sagittarius.
- A ghatika here is a sixtieth of a nakshatra, 13'20" of arc. Each zone is four ghatikas, 53'20", half in the water
  nakshatra and half in the fire one.
- A zone includes its start and leaves out its end, as a nakshatra or a pada does: Pisces 29°33'20" is inside,
  Aries 0°26'40" is not.
- It is a property of a longitude: of the Moon, the lagna or any graha.

## Sources
- **The rule:** BPHS ch. 92 v. 3, "Nakshatra Gandanta": Maharshi Parashara, *Brihat Parasara Hora Sastra*
  (tr. R. Santhanam, Ranjan Publications), "Remedies from Birth in Gandanta", p. 1026 (vol. 2).
- **A ghatika as a sixtieth of a nakshatra:** Rath, *Brihat Nakshatra*, "Nakshatra Mandala", p. 5, where he measures
  the span of Abhijit in ghatikas.

## Encoding
- `Gandanta` in `jyotish-reference`: the three junctions, each with the nakshatra that ends there and the one that
  begins. `Longitude.gandanta()` gives the zone a position falls in, if any.
- A position is counted in ghatikas from 0° Aries, so a position typed on an edge lands on the right side, as with
  padas.
- `pada.PadaReading` in `jyotish-core` gives the zone of the lagna and of each graha, citing BPHS, with a note that the
  26'40" is Rath's measure of a ghatika. `/api/natal` returns it and the page lists them.

## Left unchanged
- No score or reading uses it: it is shown, not weighed.

## Not confirmed
- **What gandanta brings**, and its remedies (BPHS ch. 92 goes on to them).
- **Whom it applies to:** BPHS speaks of birth in gandanta. Whether it is read for the Moon only, the lagna, or every
  graha.
- **Other widths:** the whole pada either side (common practice); only the last navamsa of Cancer, Scorpio and Pisces
  (Santhanam's note to the slokas on early death, BPHS vol. 1).
- **A ghatika as clock time,** 24 minutes, the other way to read BPHS: for the Moon it gives about the same arc, about
  26'.
- **Tithi gandanta and lagna gandanta** (BPHS ch. 92 vv. 2 and 4).
