# Verification of the ephemeris service

Run on 2026-12-04 with Swiss Ephemeris v2.10.04, Lahiri ayanamsa (`SE_SIDM_LAHIRI`), mean node.
The tables below are produced by the test suite (`mvn test` writes them to `target/verification/`), so they
can be regenerated at any time.

## Summary

| Check | Result |
|---|---|
| BPHS worked examples (Santhanam Vol 1 and 2), 9 charts | Every printed sign matches for all planets, Rahu/Ketu and lagna. Every nakshatra and pada implied by the book's printed degrees matches. Tilak's navamsa chart: 9 of 9 planets match; the lagna's navamsa does not (see below). |
| Printed degrees | Planets within 0–4' in most cases (worst: Moon +7.3' in the 1984 chart, +6.7' in 1944). The 1983 Adhana chart agrees to 0.3' for both lagna and Moon. |
| NASA JPL Horizons, raw tropical positions, 1800–2026 | Within 0.6 arc-seconds for the Sun, Moon and all five planets. |
| NASA JPL Horizons, 2200 and 2399 | Up to 46" (2200) and 4' (2399) for the Moon. Both sides are extrapolating Delta T (Earth's rotation) there, so these are not errors of either ephemeris. |
| Lahiri ayanamsa vs Indian Astronomical Ephemeris 2019 table | Within 0.1 arc-second. Calendar Reform Committee definition (23°15'00.658" on 21 Mar 1956) reproduced within 1". |

**The service reproduces the books' charts. None of the differences changes a sign or a nakshatra, and none
points to an error in the engine.**

## Mismatches and likely causes

1. **Lagna degrees off by 34–39' in three charts** (1984 Nisheka example, Indira Gandhi 1917, the 1959 Amala
   yoga chart). The lagna moves about 1° every 4 minutes, so this is 2–3 minutes of clock time.
   * 1984: the book's MC (94°36'06") matches ours to 12 arc-seconds, but its ascendant is 34' lower. A wrong
     birth time would move both, so the book's ascendant most likely came from a table of houses or a
     slightly different latitude, not from the clock time.
   * 1917: the planets agree (Mars, Jupiter, Saturn, Rahu within 1'), so only the lagna is affected. Birth
     time rounding or the book's house tables is the likely cause.
   * 1959: the time is given as 11 ghatis 29 vighatis after sunrise. With the almanac sunrise (upper limb,
     refraction: 05:21:27 IST) the lagna is 38' short of the book's; with the traditional Hindu sunrise
     (centre of the disc, no refraction: 05:25:39) it is 16' past it. The book's sunrise was between the two.
2. **Tilak's navamsa lagna** (Vol 1 p. 379). Book: Sagittarius. Computed: Scorpio, with the lagna at Cancer
   16°04' (Sagittarius navamsa starts at 16°40'). About 3 minutes of clock time; the book does not say if
   06:12 is local mean time or a standard time. All nine planetary navamsas match.
3. **Planets off by 1.5–4' in the 1917 and 1944 charts** (Sun, Moon, Mercury, Venus in 1917; Sun, Moon,
   Mercury, Saturn in 1944). The book's figures come from printed Indian ephemerides of the time, built on
   older planetary theory and read off by interpolation. Mars, Jupiter, Saturn and the nodes in 1917 agree within
   1', which rules out a time-zone mistake.
4. **Ayanamsa in the 1944 chart**: book 23°04'12", ours 23°04'33" (+21"). The book's value predates the 1955
   Calendar Reform Committee definition that modern "Lahiri" follows. The 1984 chart's printed ayanamsa
   (23°37'51") agrees with ours to 2".
5. **JPL offset before 1950**: the Swiss Ephemeris is 0.1–0.5" ahead of Horizons for every body equally, falling
   to zero by 1984. Because it is the same for every body it is a reference-frame/precession-model difference,
   not a planetary error, and far below anything visible in a chart.

Birth data notes: Bulsar's coordinates are not printed in the book (Valsad 20N36 72E56 used). Tagore's time is
printed as "IST" for 1861, before IST existed; both +05:30 and local mean time give the printed signs. The Vol 2
Vimshottari example gives no place (New Delhi used; the Moon's position barely depends on place).

## Sources

* Santhanam, *Brihat Parasara Hora Sastra*, Vol 1 and 2 (uploaded PDFs). Page numbers are the book's printed page numbers.
* NASA JPL Horizons API, observer table, quantity 31 (apparent ecliptic longitude of date), geocentre, UT.
  Values are stored in `ephemeris-service/src/test/resources/jpl-horizons.csv`.
* Indian Astronomical Ephemeris 2019, p. 427 (true ayanamsa table), as transcribed in the Swiss Ephemeris
  documentation, Appendix E.

## JPL Horizons differences (Swiss Ephemeris minus Horizons, arc-seconds)

Julian days: 1800-06-01, 1856-07-23, 1917-11-19, 1944-05-21, 1984-02-17, 2026-12-04, 2200-01-01, 2399-06-01.
Horizons has no Saturn after 2250.

| JD (UT) | Sun | Moon | Mercury | Venus | Mars | Jupiter | Saturn |
|---|---|---|---|---|---|---|---|
| 2378647.5 | +0.52" | +0.52" | +0.52" | +0.52" | +0.52" | +0.52" | +0.55" |
| 2399153.552917 | +0.36" | +0.36" | +0.36" | +0.36" | +0.36" | +0.32" | +0.37" |
| 2421552.240972 | +0.19" | +0.19" | +0.19" | +0.19" | +0.19" | +0.19" | +0.20" |
| 2431232.021701 | +0.10" | +0.10" | +0.10" | +0.10" | +0.10" | +0.08" | +0.14" |
| 2445748.211806 | +0.03" | -0.15" | +0.03" | +0.03" | +0.04" | +0.05" | +0.09" |
| 2461379.0 | +0.04" | +0.02" | +0.04" | +0.05" | +0.05" | +0.04" | +0.07" |
| 2524593.5 | +3.48" | +46.34" | +3.85" | +4.37" | -0.39" | +0.23" | -0.16" |
| 2597427.5 | +16.80" | +238.24" | +32.23" | +6.17" | +10.53" | -2.92" | n/a |

## Book charts in detail

Difference = computed minus book, in arc-minutes. Nakshatra shown is the computed one; a note appears only
when the book's own degree would fall in a different nakshatra or pada (none do).

### Vol 1 p. 54-55, Nisheka example, 17 Feb 1984 22:35 IST, New Delhi

Computed: UT 1984-02-17T17:05:00Z (offset +05:30:00), Lahiri ayanamsa 23°37'53"

| | Body | Book | Computed | Difference |
|---|---|---|---|---|
| | Lagna | Libra 2-23-6 | Libra 2°57'14", Chitra 3 | +34.1' |
| | Moon | Leo 14-17-0 | Leo 14°24'18", Purva Phalguni 1 | +7.3' |
| | Saturn | Libra 22-45-38 | Libra 22°42'43", Vishakha 1 | -2.9' |
| | Mars | Libra | Libra 23°46'48", Vishakha 2 | sign ok |
| | Sun | Aquarius | Aquarius 4°35'45", Dhanishta 4 | sign ok |
| | Venus | Capricorn | Capricorn 4°31'55", Uttara Ashadha 3 | sign ok |
| | Mercury | Capricorn | Capricorn 19°34'53", Shravana 3 | sign ok |
| | Jupiter | Sagittarius | Sagittarius 12°07'56", Mula 4 | sign ok |
| | Rahu | Taurus | Taurus 18°22'15" R, Rohini 3 | sign ok |
| | Ketu | Scorpio | Scorpio 18°22'15" R, Jyeshtha 1 | sign ok |
| | Ayanamsa | 23-37-51 | 23°37'53" | +1.7" |
| | MC (10th cusp) | 94°36'06" | 94°35'54" | -0.2' |

### Vol 1 p. 58, Adhana chart, 4 Jun 1983 22:40 IST, New Delhi

Computed: UT 1983-06-04T17:10:00Z (offset +05:30:00), Lahiri ayanamsa 23°37'14"

| | Body | Book | Computed | Difference |
|---|---|---|---|---|
| | Lagna | Capricorn 10-20-37 | Capricorn 10°20'19", Shravana 1 | -0.3' |
| | Moon | Aquarius 29-15-36 | Aquarius 29°15'53", Purva Bhadrapada 3 | +0.3' |
| | Mercury | Aries | Aries 26°36'13", Bharani 4 | sign ok |
| | Sun | Taurus | Taurus 19°53'35", Rohini 3 | sign ok |
| | Mars | Taurus | Taurus 19°33'55", Rohini 3 | sign ok |
| | Rahu | Gemini | Gemini 2°02'34" R, Mrigashira 3 | sign ok |
| | Venus | Cancer | Cancer 4°48'18", Pushya 1 | sign ok |
| | Jupiter | Scorpio R | Scorpio 11°27'13" R, Anuradha 3 | sign ok |
| | Saturn | Libra R | Libra 4°40'39" R, Chitra 4 | sign ok |
| | Ketu | Sagittarius | Sagittarius 2°02'34" R, Mula 1 | sign ok |
### Vol 1 p. 202, Indira Gandhi, 19 Nov 1917 23:17 IST, Allahabad 25N28 81E54

Computed: UT 1917-11-19T17:47:00Z (offset +05:30:00), Lahiri ayanamsa 22°42'53"

| | Body | Book | Computed | Difference |
|---|---|---|---|---|
| | Lagna | Cancer 28-5 | Cancer 28°44'16", Ashlesha 4 | +39.3' |
| | Saturn | Cancer 21-48 | Cancer 21°47'15", Ashlesha 2 | -0.8' |
| | Jupiter | Taurus 15-0 R | Taurus 15°00'05" R, Rohini 2 | +0.1' |
| | Ketu | Gemini 10-34 | Gemini 10°33'55" R, Ardra 2 | -0.1' |
| | Mars | Leo 16-23 | Leo 16°22'37", Purva Phalguni 1 | -0.4' |
| | Mercury | Scorpio 13-11 | Scorpio 13°14'09", Anuradha 3 | +3.2' |
| | Sun | Scorpio 4-4 | Scorpio 4°07'46", Anuradha 1 | +3.8' |
| | Venus | Sagittarius 20-57 | Sagittarius 21°00'35", Purva Ashadha 3 | +3.6' |
| | Rahu | Sagittarius 10-34 | Sagittarius 10°33'55" R, Mula 4 | -0.1' |
| | Moon | Capricorn 5-35 | Capricorn 5°38'44", Uttara Ashadha 3 | +3.7' |

### Vol 1 p. 225, Morarji Desai, 29 Feb 1896 12:58 LMT, Bulsar (20N36 72E56 assumed)

Computed: UT 1896-02-29T08:06:16Z (offset +04:51:44), Lahiri ayanamsa 22°24'34"

| | Body | Book | Computed | Difference |
|---|---|---|---|---|
| | Lagna | Gemini | Gemini 9°54'04", Ardra 1 | sign ok |
| | Jupiter | Cancer | Cancer 7°39'04" R, Pushya 2 | sign ok |
| | Moon | Leo | Leo 25°05'59", Purva Phalguni 4 | sign ok |
| | Ketu | Leo | Leo 10°58'23" R, Magha 4 | sign ok |
| | Saturn | Libra | Libra 26°41'32" R, Vishakha 3 | sign ok |
| | Mars | Capricorn | Capricorn 5°14'32", Uttara Ashadha 3 | sign ok |
| | Mercury | Capricorn | Capricorn 21°16'41", Shravana 4 | sign ok |
| | Venus | Capricorn | Capricorn 14°34'13", Shravana 2 | sign ok |
| | Sun | Aquarius | Aquarius 17°52'09", Shatabhisha 4 | sign ok |
| | Rahu | Aquarius | Aquarius 10°58'23" R, Shatabhisha 2 | sign ok |

### Vol 1 p. 227, Rabindranath Tagore, 7 May 1861 03:15 (+05:30), 22N35 88E30

Computed: UT 1861-05-06T21:45:00Z (offset +05:30:00), Lahiri ayanamsa 21°55'30"

| | Body | Book | Computed | Difference |
|---|---|---|---|---|
| | Lagna | Pisces | Pisces 20°37'48", Revati 2 | sign ok |
| | Moon | Pisces | Pisces 20°55'35", Revati 2 | sign ok |
| | Sun | Aries | Aries 24°22'07", Bharani 4 | sign ok |
| | Mercury | Aries | Aries 7°53'55", Ashwini 3 | sign ok |
| | Venus | Aries | Aries 23°05'53", Bharani 3 | sign ok |
| | Mars | Gemini | Gemini 0°10'06", Mrigashira 3 | sign ok |
| | Ketu | Gemini | Gemini 24°50'37" R, Punarvasu 2 | sign ok |
| | Jupiter | Cancer | Cancer 25°56'55", Ashlesha 3 | sign ok |
| | Saturn | Leo | Leo 10°44'35", Magha 4 | sign ok |
| | Rahu | Sagittarius | Sagittarius 24°50'37" R, Purva Ashadha 4 | sign ok |

### Vol 1 p. 227, Rabindranath Tagore, 7 May 1861 03:15 (LMT), 22N35 88E30

Computed: UT 1861-05-06T21:21:00Z (offset +05:54:00), Lahiri ayanamsa 21°55'30"

| | Body | Book | Computed | Difference |
|---|---|---|---|---|
| | Lagna | Pisces | Pisces 12°40'28", Uttara Bhadrapada 3 | sign ok |
| | Moon | Pisces | Pisces 20°43'44", Revati 2 | sign ok |
| | Sun | Aries | Aries 24°21'09", Bharani 4 | sign ok |
| | Mercury | Aries | Aries 7°52'06", Ashwini 3 | sign ok |
| | Venus | Aries | Aries 23°04'39", Bharani 3 | sign ok |
| | Mars | Gemini | Gemini 0°09'27", Mrigashira 3 | sign ok |
| | Ketu | Gemini | Gemini 24°50'41" R, Punarvasu 2 | sign ok |
| | Jupiter | Cancer | Cancer 25°56'51", Ashlesha 3 | sign ok |
| | Saturn | Leo | Leo 10°44'35", Magha 4 | sign ok |
| | Rahu | Sagittarius | Sagittarius 24°50'41" R, Purva Ashadha 4 | sign ok |

### Vol 1 p. 371, Amala yoga, 16 May 1959 11gh 29vi after sunrise (05:21:27 IST, upper limb) = 09:57:03 IST, 26N29 80E21

Computed: UT 1959-05-16T04:27:03.713Z (offset +05:30:00), Lahiri ayanamsa 23°17'25"

| | Body | Book | Computed | Difference |
|---|---|---|---|---|
| | Lagna | Cancer 6-9 | Cancer 5°31'02", Pushya 1 | -38.0' |
| | Ketu | Pisces 17-36 | Pisces 17°36'21" R, Revati 1 | +0.4' |
| | Mercury | Aries 12-18 | Aries 12°20'30", Ashwini 4 | +2.5' |
| | Sun | Taurus 1-17 | Taurus 1°17'06", Krittika 2 | +0.1' |
| | Mars | Gemini 27-17 | Gemini 27°17'23", Punarvasu 3 | +0.4' |
| | Venus | Gemini 12-57 | Gemini 12°58'13", Ardra 2 | +1.2' |
| | Moon | Leo 5-29 | Leo 5°30'29", Magha 2 | +1.5' |
| | Rahu | Virgo 17-36 | Virgo 17°36'21" R, Hasta 3 | +0.4' |
| | Jupiter | Scorpio 4-10 | Scorpio 4°10'20" R, Anuradha 1 | +0.3' |
| | Saturn | Sagittarius 13-6 | Sagittarius 13°05'19" R, Mula 4 | -0.7' |

### Vol 1 p. 379, Bal Gangadhar Tilak, 23 Jul 1856 06:12 LMT, 18N32 73E57

Computed: UT 1856-07-23T01:16:12Z (offset +04:55:48), Lahiri ayanamsa 21°51'10"

| | Body | Book | Computed | Difference |
|---|---|---|---|---|
| | Lagna | Cancer | Cancer 16°03'50", Pushya 4 | sign ok |
| | Sun | Cancer | Cancer 8°27'13", Pushya 2 | sign ok |
| | Venus | Cancer | Cancer 9°05'54", Pushya 2 | sign ok |
| | Mercury | Gemini | Gemini 21°03'54", Punarvasu 1 | sign ok |
| | Saturn | Gemini | Gemini 15°21'40", Ardra 3 | sign ok |
| | Mars | Libra | Libra 3°41'38", Chitra 4 | sign ok |
| | Ketu | Virgo | Virgo 27°31'09" R, Chitra 2 | sign ok |
| | Jupiter | Pisces | Pisces 17°16'29", Revati 1 | sign ok |
| | Moon | Pisces | Pisces 17°41'08", Revati 1 | sign ok |
| | Rahu | Pisces | Pisces 27°31'09" R, Revati 4 | sign ok |
| | **Navamsa** | | | |
| | Sun D9 | Virgo | Virgo | ok |
| | Ketu D9 | Virgo | Virgo | ok |
| | Mars D9 | Scorpio | Scorpio | ok |
| | Moon D9 | Sagittarius | Sagittarius | ok |
| | Saturn D9 | Aquarius | Aquarius | ok |
| | Venus D9 | Virgo | Virgo | ok |
| | Mercury D9 | Aries | Aries | ok |
| | Jupiter D9 | Sagittarius | Sagittarius | ok |
| | Rahu D9 | Pisces | Pisces | ok |
| | Lagna D9 | Sagittarius | Scorpio (lagna 16°03'50"; Sagittarius needs 16°40'+) | MISMATCH |

### Vol 1 p. 419-420, Pindayu example, 21 May 1944 19:01:15 war time, 13N40 79E20

Computed: UT 1944-05-21T12:31:15Z (offset +06:30:00), Lahiri ayanamsa 23°04'33"

| | Body | Book | Computed | Difference |
|---|---|---|---|---|
| | Lagna | Scorpio 0-48-34 | Scorpio 0°44'38", Vishakha 4 | -3.9' |
| | Sun | Taurus 7-12-18 | Taurus 7°13'54", Krittika 4 | +1.6' |
| | Moon | Aries 27-35-46 | Aries 27°42'28", Krittika 1 | +6.7' |
| | Mars | Cancer 6-18-46 | Cancer 6°18'27", Pushya 1 | -0.3' |
| | Mercury | Aries 14-54-13 | Aries 14°55'54", Bharani 1 | +1.7' |
| | Jupiter | Cancer 26-7-13 | Cancer 26°07'39", Ashlesha 3 | +0.4' |
| | Venus | Aries 27-17-50 | Aries 27°18'12", Krittika 1 | +0.4' |
| | Saturn | Gemini 3-9-41 | Gemini 3°08'03", Mrigashira 3 | -1.6' |
| | Rahu | Cancer | Cancer 7°36'49" R, Pushya 2 | sign ok |
| | Ketu | Capricorn | Capricorn 7°36'49" R, Uttara Ashadha 4 | sign ok |
| | Ayanamsa | 23-4-12 | 23°04'33" | +21.0" |

### Vol 2 ch. 46, Vimshottari example, 23 Nov 1930 14:15 IST

Computed: UT 1930-11-23T08:45:00Z (offset +05:30:00), Lahiri ayanamsa 22°53'23"

| | Body | Book | Computed | Difference |
|---|---|---|---|---|
| | Moon | Sagittarius 13-0 | Sagittarius 12°59'06", Mula 4 | -0.9' |
| | Moon nakshatra | Mula pada 4 | Mula pada 4 | ok |

