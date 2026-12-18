# The dasha year

Confirmed 2026-12-14: dasha years are counted by the Sun's actual motion. Until then the code used a flat 365.25 days.

## Rule
1. A dasha year is the time the Sun takes to come back to the sidereal longitude it had at birth: one solar return.
2. Parts of a year are parts of that circle: half a year is 180° of the Sun's motion, not half the days. The Sun moves faster
   in January than in July, so equal parts of a year differ in days.
3. It holds at every level: dasha, antardasha and pratyantardasha.

## Sources
- The texts give the dashas in years and leave the year open. This is the convention of the dates printed in Sanjay Rath,
  *Brihat Nakshatra* (ed. Chistabo, 2014):
  - the twelve 9-year periods of Mahatma Gandhi's Shula dasha, printed to the second (p. 68), come out within a minute over
    108 years; a flat 365.25 days is 1 hour off at the first and 16 at the last;
  - the antardasha, pratyantardasha and nine shorter periods printed on p. 48 all come out on the printed day; a flat year is
    about two days off there.

## Encoding
- `SolarYear.after(birth, years)`, from the Swiss Ephemeris Sun with the charts' Lahiri ayanamsa (`SwissEphSolarYear`).
  `ParashariVimshottariCalculator` takes every start and end from it.

## What it changes
- Dates move by up to about four and a half days: up to four from the Sun's uneven motion, and the rest because its year is nine
  minutes longer than 365.25 days. The order and the lengths in years stay the same, and so does the balance at birth in years.
- A moment close to a boundary can fall under another lord. This matters most for pratyantardashas.

## Left unchanged
- **The life timeline's columns** are still even months of a flat year. They are a grid for display, not dasha periods.

## Not confirmed
- **Other years in use:** 360 days (savana), 365.2425 days (Gregorian).
