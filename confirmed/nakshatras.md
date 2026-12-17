# Nakshatras: order, lords, nadis, tattvas, pada aims and vargottama padas

Confirmed 2026-12-14: the 27 nakshatras in order, the lord, nadi and tattva of each, and the aims
of the four padas. Confirmed 2026-12-17: the vargottama padas, and Rath as the source of the pada aims.

<!-- ConfirmedNakshatrasTest reads all three tables. -->
| No. | Nakshatra | Lord | Nadi | Tattva |
|---|---|---|---|---|
| 1 | Ashwini | Ketu | Adya | Prithvi |
| 2 | Bharani | Venus | Madhya | Prithvi |
| 3 | Krittika | Sun | Antya | Prithvi |
| 4 | Rohini | Moon | Antya | Prithvi |
| 5 | Mrigashira | Mars | Madhya | Prithvi |
| 6 | Ardra | Rahu | Adya | Jala |
| 7 | Punarvasu | Jupiter | Adya | Jala |
| 8 | Pushya | Saturn | Madhya | Jala |
| 9 | Ashlesha | Mercury | Antya | Jala |
| 10 | Magha | Ketu | Antya | Jala |
| 11 | Purva Phalguni | Venus | Madhya | Jala |
| 12 | Uttara Phalguni | Sun | Adya | Agni |
| 13 | Hasta | Moon | Adya | Agni |
| 14 | Chitra | Mars | Madhya | Agni |
| 15 | Swati | Rahu | Antya | Agni |
| 16 | Vishakha | Jupiter | Antya | Agni |
| 17 | Anuradha | Saturn | Madhya | Vayu |
| 18 | Jyeshtha | Mercury | Adya | Vayu |
| 19 | Mula | Ketu | Adya | Vayu |
| 20 | Purva Ashadha | Venus | Madhya | Vayu |
| 21 | Uttara Ashadha | Sun | Antya | Vayu |
| 22 | Shravana | Moon | Antya | Vayu |
| 23 | Dhanishta | Mars | Madhya | Akasha |
| 24 | Shatabhisha | Rahu | Adya | Akasha |
| 25 | Purva Bhadrapada | Jupiter | Adya | Akasha |
| 26 | Uttara Bhadrapada | Saturn | Madhya | Akasha |
| 27 | Revati | Mercury | Antya | Akasha |

Every nakshatra has four padas, each with an aim:

| Pada | Aim |
|---|---|
| 1 | Dharma |
| 2 | Artha |
| 3 | Kama |
| 4 | Moksha |

Twelve padas are vargottama, one in each sign:

| Sign | Nakshatra | Pada | Navamsa of the sign |
|---|---|---|---|
| Aries | Ashwini | 1 | 1st |
| Taurus | Rohini | 2 | 5th |
| Gemini | Punarvasu | 3 | 9th |
| Cancer | Punarvasu | 4 | 1st |
| Leo | Purva Phalguni | 1 | 5th |
| Virgo | Chitra | 2 | 9th |
| Libra | Chitra | 3 | 1st |
| Scorpio | Anuradha | 4 | 5th |
| Sagittarius | Uttara Ashadha | 1 | 9th |
| Capricorn | Uttara Ashadha | 2 | 1st |
| Aquarius | Shatabhisha | 3 | 5th |
| Pisces | Revati | 4 | 9th |

## Meaning
- The nakshatras are equal: 13°20' each, from 0° Aries. A pada is 3°20'.
- The lords repeat every nine, in the order of the Vimshottari dashas. The nadis repeat every six: Adya, Madhya,
  Antya, Antya, Madhya, Adya.
- The tattvas (primordial elements) rule the nakshatras in five runs of 5 and 6 in turn: Prithvi (earth, solid) 1 to 5,
  Jala (water, liquid) 6 to 11, Agni (fire, energy) 12 to 16, Vayu (air, gas) 17 to 22, Akasha (ether) 23 to 27.
- A nakshatra's tattva is not the element of the sign it lies in: Ashwini is Prithvi, in Aries, a sign of fire.
- A pada's aim matches the element of its navamsa sign: dharma fire, artha earth, kama air, moksha water.
- A pada is vargottama when its navamsa sign is the sign it lies in: the first navamsa of a movable sign, the fifth of
  a fixed sign, the ninth of a dual sign. A graha in such a pada is vargottama; this is the same test the strength
  model and the yogas already make with the navamsa chart.

## Sources
- **Order, lords, nadis and aims:** given by the project owner.
- **Lords:** also BPHS ch. 46 vv. 12–16 (Vimshottari).
- **Order and names:** also the slide in Rath's *Nakshatra* lecture.
- **Nadis:** Rath, *Brihat Nakshatra*, "Nakshatra Mandala", for 12 of the 27 (those in his examples); all 12 agree.
- **Tattvas:** Rath, *Brihat Nakshatra*, p. 17.
- **Pada aims:** also Rath, *Brihat Nakshatra*, "Teachings of Sri Narada", "Pada results", p. 230: the table's
  Ayana row.
- **Vargottama:** C.S. Patel, *Navamsa in Astrology* (Sagar Publications, 1997, reprinted 2001), "Vargottama Navamsa",
  pp. 22–23, after Jataka Parijata 1.34: the first navamsa of a movable sign, the middle one of a fixed sign, the last
  of a dual sign. Rath uses it so too, e.g. for a Moon in Rohini 2 in Taurus, *Brihat Nakshatra* p. 230.
- **The other nadis:** no text cited yet.

## Encoding
- `Nakshatra` in `jyotish-reference` is the only place the program keeps these facts. Numbers, starts, padas and the lists
  by lord, nadi or tattva are worked out from it. `Pada.aim()` comes from the pada's number, `Pada.vargottama()` from
  its sign and navamsa sign.
- `pada.PadaReading` in `jyotish-core` marks the lagna and each graha whose pada is vargottama, citing Patel;
  `/api/natal` returns it and the page lists them.
- Planets are always `Graha` constants. `Graha.find` and `Nakshatra.find` turn a written name into one.

## Left unchanged
- **Scoring:** no score uses the nadis, the tattvas or the pada aims yet. The strength model and the yogas keep their
  own vargottama test on the navamsa chart; `ConfirmedNakshatrasTest` checks that the two agree for every pada.
- **Dashas:** the order and years are as before.

## Not confirmed
- **Nakshatras of unequal length**, and **Abhijit** as a 28th for anything but the count of the special nakshatras
  (`special-nakshatras.md`). Both are mentioned in Rath's *Deep Introduction to Nakshatras*.
- **An aim for each whole nakshatra**, a different scheme from the pada aims.
- **A tattva for each pada:** the same table of Rath's (p. 230) labels the padas Agni, Prithvi, Vayu and Akasha, so
  pada 4 Akasha, not the water of its navamsa sign.
- **What a pada gives:** Narada's one word for each of the 108 (the same table), and other texts' readings.
- **Other special padas:** Pushkara navamsa, and the Moon's own, exaltation and debilitation navamsas.
