# Nakshatras: order, lords, nadis and pada aims

Confirmed 2026-12-14: the 27 nakshatras in order, the lord and nadi of each, and the aims of the four padas.

<!-- ConfirmedNakshatrasTest reads both tables. -->
| No. | Nakshatra | Lord | Nadi |
|---|---|---|---|
| 1 | Ashwini | Ketu | Adya |
| 2 | Bharani | Venus | Madhya |
| 3 | Krittika | Sun | Antya |
| 4 | Rohini | Moon | Antya |
| 5 | Mrigashira | Mars | Madhya |
| 6 | Ardra | Rahu | Adya |
| 7 | Punarvasu | Jupiter | Adya |
| 8 | Pushya | Saturn | Madhya |
| 9 | Ashlesha | Mercury | Antya |
| 10 | Magha | Ketu | Antya |
| 11 | Purva Phalguni | Venus | Madhya |
| 12 | Uttara Phalguni | Sun | Adya |
| 13 | Hasta | Moon | Adya |
| 14 | Chitra | Mars | Madhya |
| 15 | Swati | Rahu | Antya |
| 16 | Vishakha | Jupiter | Antya |
| 17 | Anuradha | Saturn | Madhya |
| 18 | Jyeshtha | Mercury | Adya |
| 19 | Mula | Ketu | Adya |
| 20 | Purva Ashadha | Venus | Madhya |
| 21 | Uttara Ashadha | Sun | Antya |
| 22 | Shravana | Moon | Antya |
| 23 | Dhanishta | Mars | Madhya |
| 24 | Shatabhisha | Rahu | Adya |
| 25 | Purva Bhadrapada | Jupiter | Adya |
| 26 | Uttara Bhadrapada | Saturn | Madhya |
| 27 | Revati | Mercury | Antya |

Every nakshatra has four padas, each with an aim:

| Pada | Aim |
|---|---|
| 1 | Dharma |
| 2 | Artha |
| 3 | Kama |
| 4 | Moksha |

## Meaning
- The nakshatras are equal: 13°20' each, from 0° Aries. A pada is 3°20'.
- The lords repeat every nine, in the order of the Vimshottari dashas. The nadis repeat every six: Adya, Madhya,
  Antya, Antya, Madhya, Adya.
- A pada's aim matches the element of its navamsa sign: dharma fire, artha earth, kama air, moksha water.

## Sources
- **Order, lords, nadis and aims:** given by the project owner.
- **Lords:** also BPHS ch. 46 vv. 12–16 (Vimshottari).
- **Order and names:** also the slide in Rath's *Nakshatra* lecture.
- **Nadis:** Rath, *Brihat Nakshatra*, "Nakshatra Mandala", for 12 of the 27 (those in his examples); all 12 agree.
- **The other nadis, and the pada aims:** no text cited yet.

## Encoding
- `Nakshatra` in `jyotish-reference` is the only place the program keeps these facts. Numbers, starts, padas and the lists
  by lord or nadi are worked out from it. `Pada.aim()` comes from the pada's number.
- Planets are always `Graha` constants. `Graha.find` and `Nakshatra.find` turn a written name into one.

## Left unchanged
- **Scoring:** no score uses the nadis or the pada aims yet.
- **Dashas:** the order and years are as before.

## Not confirmed
- **Abhijit** as a 28th nakshatra, and nakshatras of unequal length (both mentioned in Rath's *Deep Introduction to
  Nakshatras*).
- **An aim for each whole nakshatra**, a different scheme from the pada aims.
