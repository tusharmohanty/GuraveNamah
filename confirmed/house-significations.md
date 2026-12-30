# What the houses signify, as Rath uses them

Confirmed 2026-12-28 as reference information: a house has several significations, and these are the ones Rath uses in his
Tithi Pravesh lectures. How to choose between them in a chart is not confirmed.

## Rule
1. Each house signifies all the things listed. They are separated by semicolons, in no order of weight. A dash means the
   lectures give nothing for the house itself. The words are ours, after his.
2. No rule of the model reads this list, and it changes none: study stays with the 5th ([education.md](education.md)).
3. Each house of a chart is read with the **lord of its sign**: where that lord sits and in what **dignity**. A sign
   with a co-lord has two lords ([lordship.md](lordship.md)), and both are given. Rahu and Ketu have only sign dignities: exalted, moolatrikona, own sign,
   debilitated.

<!-- ConfirmedHousesTest reads this table. -->
| House | Signifies | At |
|---|---|---|
| 1 | — | |
| 2 | money; food; speech; family | #5, 05:12 |
| 3 | — | |
| 4 | mother and her protection; home; property | #9, 03:53 and 09:03; #7, 04:02 |
| 5 | meditation | #7, 05:32 |
| 6 | service, a job; celibacy | #6, 04:29; #9, 07:11 |
| 7 | marriage | #6, 06:52 |
| 8 | transformation; past karma, outside one's control; other people's money | #6, 00:56 and 07:33; #7, 07:14 |
| 9 | good fortune | #7, 04:02 |
| 10 | vows and promises; decisions | #9, 00:57 |
| 11 | the next life | #6, 03:47 |
| 12 | renunciation | #9, 10:46 |

## Sources
- Sanjay Rath, Tithi Pravesh #6 (video lecture, youtube.com/watch?v=aD226iH67bs): "Is 6th the house of service?". The video has
  no captions; read from a Whisper transcript made on 2026-12-28, not proofread.
- "#5" (youtube.com/watch?v=Vm9RJfMrqcY), "#7" (youtube.com/watch?v=ngccWQ6DvPE) and "#9" (youtube.com/watch?v=MWxgK24iin0),
  read from YouTube's own captions, not proofread. The At column is the start of the passage.

- Rule 3 is the owner's (2026-12-28). Rath does the same in "#6", 02:00-04:29 (both lords of the sign, and their houses) and
  "#7", from 00:00 ("the lord of the sign is exalted in the eighth house").

## Encoding
- `house.HouseReading` in `jyotish-core` for rule 3, on the Tithi Pravesh year chart; `Dignity.judgedFor` for the nodes.
- `House` in `jyotish-reference`. The Tithi Pravesh tab shows the whole list for the house of the weekday lord and of its
  sign's lords.
- `AntardashaRules.Theme` is a different thing: the results BPHS names for the antardashas, each mapped to houses.

## Not confirmed
- **Learning from the 2nd** (#6, 09:01, of Mercury there) and **school from the 4th** (#9, 08:07): the confirmed rule reads
  study from the 5th.
- **The 1st and 3rd:** nothing is given for them. He only counts the 3rd among the bad houses, with the 8th and 12th (#6, 08:16).
- **What needs a certain planet in the house,** so is not the house's own: fame with the Moon in the 1st or 7th (#7, 02:07),
  foreigners with Rahu in the 11th (#7, 04:48), and hospital with a weak weekday lord in the 6th, 8th or 12th (#5, 01:33).
- **What a lord's dignity does to its house:** it is shown, not scored.
- **How to choose** among a house's significations: he goes by the planet, the houses it owns and the lord of its sign.
