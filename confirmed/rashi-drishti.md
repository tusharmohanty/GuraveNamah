# Rashi drishti: the aspects of the signs

Confirmed 2026-12-30: the owner asked for it beside graha drishti. What it brings is not confirmed.

## Rule
1. A movable sign aspects the three fixed signs other than the one next to it. A fixed sign aspects the three movable signs
   other than the one next to it. The dual signs aspect each other.
2. A planet aspects the signs its own sign aspects, and the planets in them. Degrees do not matter, and there are no partial
   aspects.
3. It is the same for all nine planets, Rahu and Ketu included.

<!-- ConfirmedRashiDrishtiTest reads this table. -->
| Sign | Aspects |
|---|---|
| Aries | Leo, Scorpio, Aquarius |
| Taurus | Cancer, Libra, Capricorn |
| Gemini | Virgo, Sagittarius, Pisces |
| Cancer | Scorpio, Aquarius, Taurus |
| Leo | Libra, Capricorn, Aries |
| Virgo | Sagittarius, Pisces, Gemini |
| Libra | Aquarius, Taurus, Leo |
| Scorpio | Capricorn, Aries, Cancer |
| Sagittarius | Pisces, Gemini, Virgo |
| Capricorn | Taurus, Leo, Scorpio |
| Aquarius | Aries, Cancer, Libra |
| Pisces | Gemini, Virgo, Sagittarius |

## Sources
- Maharshi Parashara, Brihat Parasara Hora Sastra (tr. R. Santhanam, Ranjan Publications), "Aspects Of The Signs", 8.1–5
  (vol. 1, p. 105 on): the signs in 1–3, the planets in 4–5. Aries, Taurus and Gemini
  are his own examples. His note adds that Jaimini uses the same aspects.

## Encoding
- `Rashi.aspects` in `jyotish-reference`; `drishti.DrishtiReading` for a chart's planets.

## Left unchanged
- Graha drishti ([aspects.md](aspects.md)) and every score: rashi drishti is shown, not scored.
- Drishti is shown in the birth chart and the Tithi Pravesh year chart, not in the divisional charts.
