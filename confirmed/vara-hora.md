# Vara and hora: the lords of the day and of its hours

Confirmed 2026-12-18: the speed order of the grahas, the lords of the seven weekdays and of every hora, and how a day
and its horas are counted from sunrise. What the lord of the day or of the hora brings in a chart is not confirmed yet.

## Rule
1. The **speed order** of the seven grahas, slowest first, is the order of the horas. The Sun's place stands for the
   Earth's motion around it.

<!-- ConfirmedVaraHoraTest reads this table. -->
| Speed | Graha |
|---|---|
| 1 | Saturn |
| 2 | Jupiter |
| 3 | Mars |
| 4 | Sun |
| 5 | Venus |
| 6 | Mercury |
| 7 | Moon |

2. A **Vedic day** runs from sunrise to the next sunrise. It is the weekday of the date its sunrise falls on, so a birth
   after midnight but before sunrise belongs to the day before.
3. The day has 24 **horas**: the span from its sunrise to the next sunrise, in 24 equal parts. They follow the sunrise
   (kala), never the clock (mahakala).
4. The first hora is the day lord's. Each next hora goes to the next graha in the speed order, from the Moon round again
   to Saturn.
5. The lord of the 25th hora, the first of the next day, rules the next day: it is the 4th from the day lord in the speed
   order. The Sun takes the first day and its first hora, as the king takes the first portion. That gives the weekdays:

<!-- ConfirmedVaraHoraTest reads this table. -->
| Day | Vara | Lord |
|---|---|---|
| Sunday | Ravivara | Sun |
| Monday | Somavara | Moon |
| Tuesday | Mangalavara | Mars |
| Wednesday | Budhavara | Mercury |
| Thursday | Guruvara | Jupiter |
| Friday | Shukravara | Venus |
| Saturday | Shanivara | Saturn |

6. Only the seven grahas from the Sun to Saturn can hold Ra, so Rahu and Ketu rule no day and no hora.

## Sources
- Sanjay Rath, "Graha Names and Order", Learn Brihaspati Jyotisha, Navagraha-01: a video lecture, SJC Chennai, uploaded
  2015-04-07, https://www.youtube.com/watch?v=XI_hdVIOH9E (08:18). The speed order at 00:03; the horas and the lord of
  the 25th at 01:02–03:31; Rahu and Ketu at 04:11; counting from sunrise, kala and mahakala, at 05:49–07:37. His slides
  "Hora and Vara (Weekdays) Order" list all 24 horas of every day.
- Read from the automatic transcript (Whisper, 84% agreement with YouTube's captions) and the slides' text, not
  proofread against the video.
- **Equal parts** (rule 3) is the owner's choice: Rath counts 24 horas from sunrise to the next sunrise without saying
  how long each is. Santhanam's Shadbala (BPHS ch. 27) counts hours of 60 minutes from sunrise. The two differ only
  within minutes of a boundary.

## Encoding
- `Graha.BY_SPEED` and `Vara` in `jyotish-reference`: the speed order, the seven days with their lords, and the lord of
  every hora of a day.
- `vara.VaraHora` in `jyotish-core`: the day, its date and the hora of a chart's moment, from the sunrise and next
  sunrise of its `Sky`.
- Shadbala's vara and hora bala take their lords from `VaraHora`, and Santhanam's ahargana takes its date from it.

## Left unchanged
- **The abda and masa lords** of Shadbala, still counted by Santhanam's ahargana.
- **Sunrise:** the upper limb with refraction, as `SwissEphSkyCalculator` finds it.

## Not confirmed
- **What the day lord shows:** Rath says it is where Ra, the source of the pranas and of health, is stationed in the
  chart (04:39–05:49).
- **What the hora lord brings**, at birth or in a muhurta.
- **Horas of unequal length:** twelve for the day and twelve for the night.
