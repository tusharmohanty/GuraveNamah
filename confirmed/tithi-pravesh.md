# Tithi Pravesh: the yearly return of the birth tithi

Confirmed 2026-12-28: when a person's Tithi Pravesh falls, and the place its chart is cast for, and
the ruler of the year. How to read the rest of the year chart is not confirmed yet.

## Rule
1. A **tithi** is 12° of the Moon's motion away from the Sun: fifteen waxing (shukla), fifteen waning (krishna).
2. The **Tithi Pravesh** is the moment in each year when the Moon is again at exactly its birth angle from the Sun, while the
   Sun is in its birth sign (sidereal).
3. The Sun stays 29.4 to 31.5 days in a sign, and the angle returns about every 29.5 days, so a year can have two such
   moments and, seldom, none. The one with the **Sun closest to its birth degree** is taken:

<!-- ConfirmedTithiPraveshTest reads this table. -->
| Returns in the birth sign | Taken | Choice |
|---|---|---|
| 1 | that one | Only |
| 2 | the one with the Sun closer to its birth degree | Closer |
| 0 | the one with the Sun closest to its birth degree, outside the sign | Outside |

4. The year chart is cast for that moment and for the **birthplace**, wherever the person lives now.
5. The year runs from one Tithi Pravesh to the next.
6. The **ruler of the year** is the lord of the hora in which the Tithi Pravesh falls, the hora counted from sunrise
   ([vara-hora.md](vara-hora.md)).
7. The **remedy** for the day is an abhisheka of the Shivalinga, done by a priest in the person's name while they watch. It is
   the same for everyone and every year; nothing in the chart changes it. The offering is chosen by need:

<!-- ConfirmedTithiPraveshTest reads this table. -->
| Offering | Shown as | Brings |
|---|---|---|
| Water | Water | cleansing |
| Milk | Raw milk, not boiled | better health |
| Honey | Honey | wealth |
| Leaf | A green leaf | an end to quarrels, and peace |
| Flower | A flower | love |

8. The **weekday** the Tithi Pravesh falls on, counted from sunrise, colours the year. This is reference information, in
   short words of ours after his:

<!-- ConfirmedTithiPraveshTest reads this table. -->
| Weekday | The year |
|---|---|
| Sunday | ego: leave space for others |
| Monday | beautiful, a white light |
| Tuesday | quick to fight: a red light, so brake |
| Wednesday | always on the go, a green light |
| Thursday | good, the golden light of sunrise |
| Friday | romance, the light of sunset |
| Saturday | problems may come up: a year to take care |

9. The **lord of the weekday** is shown with its house in the year chart, the lord of the sign it sits in (both, if the sign has
   a co-lord) and the houses those sit in, with all that each house signifies
   ([house-significations.md](house-significations.md)). Which of them applies is not said.

## Sources
- Sanjay Rath and P.V.R. Narasimha Rao, Tithi Pravesha (srath.com), section "Tithi Pravesha Chakra", for rules 2 and 4:
  https://srath.com/jyoti%E1%B9%A3a/tithi-pravesa/tithi-pravesha/ (read 2026-12-28). They prefer the Sun's sign at the
  return to the lunar month, which they take to be a civil convenience.
- Sanjay Rath, "Tithi Pravesh Chakra", a video lecture, uploaded 2013-03-20, https://www.youtube.com/watch?v=HJ0DKYW-xnY
  (12:43): the tithi at 02:17–05:34, the exact return and the annual chart at 09:50. Read from the automatic transcript.
- Sanjay Rath, "Tithi Pravesh #2" to "#9", the rest of that series on his channel (#6 has no captions: read from a
  Whisper transcript). The others are read from YouTube's own captions, not proofread. "#2", 01:01–02:01: the Sun must be in the birth sign.
- Sanjay Rath, Tithi Pravesh #2 (video lecture, youtube.com/watch?v=2B327jVWz_k), for rule 7: "there is one remedy that I must do",
  from 03:56, and the offerings from 05:01. "#3", 05:30: any temple will do, if it has a Shivalinga.
- Sanjay Rath, Tithi Pravesh #3 (video lecture, youtube.com/watch?v=4oCYFVroDkU), from 00:00, for rule 8: "it all depends on what day it is falling".
  Wednesday, Friday and the lights are from "#4" (youtube.com/watch?v=sxE-8SV6uHs), from 08:00. For Saturday he also speaks of
  disease; the text leaves that out.
- Sanjay Rath, Tithi Pravesh #6 (video lecture, youtube.com/watch?v=aD226iH67bs), 00:56-07:33, for rule 9, on his own year
  1990-91: "the lord of the day insists that this must happen this year".
- Sanjay Rath, Tithi Pravesh #5 (video lecture, youtube.com/watch?v=Vm9RJfMrqcY), 05:12, for rule 6: "the planet who rules
  that hour is the most important planet". Notes of Rao's class on parasara.net say the same, and count the hora from sunrise.
- **The choice in rule 3 is the owner's.** No source was found that says what to do with two returns or none. The article
  even says that the Sun's longitude within the sign is not as relevant as the sign itself.

## Encoding
- `Tithi`, `Offering` and `Vara.year` in `jyotish-reference`. The remedy is reference information: the page shows it as it stands.
- `pravesh.TithiPravesh.choose` in `jyotish-core` picks the return; `SwissEphTithiPraveshCalculator` finds them, with the
  charts' Lahiri ayanamsa; `pravesh.YearReading` adds the chart, the lords of its day and hora from `VaraHora`,
  the `pravesh.DayLord`, and the `pravesh.Ruler` of the year with its houses and dignity.

## Not confirmed
- **What the ruler brings:** the panel says where it stands, not what follows from it.
- **The rest of Rath's reading (#5):** the lord of the weekday for health and energy, weak in the 6th, 8th or 12th; the year's
  nakshatra and yoga the same as at birth, ahead of it or behind it.
- **Remedies from the chart:** "#3" mentions others during the year without naming them.
- **The dasha of the year:** Rath uses Vimshottari within the year (his article on India, 2008), Rao Tithi Ashtottari.
- **The same lunar month** instead of the Sun's sign, as in notes of Rao's class on parasara.net.
- **Monthly and daily** pravesh charts.
