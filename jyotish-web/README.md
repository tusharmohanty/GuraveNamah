# jyotish-web: dasha and transit heat viewer

One page and its REST endpoints. The page paints a North Indian chart in which each house has two shades:
the outer band is the running Vimshottari dasha (MD, AD, PD), the inner diamond is the transits. Red is
stressful, blue is supportive, depth of colour is how strongly the house is lit. A slider, year and month
pickers and a lifetime strip (12 houses, one column per month) move through time; tapping a house lists why it is lit.

The scoring is `guravenamah.jyotish.activation.DashaTransitActivation` in jyotish-core; its Javadoc gives every
weight. It is not a BPHS procedure and every weight is [Invented], to be tuned on real charts.

## Run

```
ephemeris-service/native/build.sh          # once
mvn install                                # from the repository root
SWE_LIB=ephemeris-service/build/native/libswejni.so SWE_EPHE_PATH=ephemeris-service/build/native/ephe \
  java -jar jyotish-web/target/jyotish-web-0.1.0.jar
```

On macOS the library is `libswejni.dylib` instead of `libswejni.so`; the Maven build picks the right name by itself.

Open http://localhost:8080/. Or with Docker: `docker build -f jyotish-web/Dockerfile -t guravenamah/jyotish-web .`
then `docker run -p 8080:8080 guravenamah/jyotish-web`.

The page needs a running server: without one it says it is not connected and shows no chart. A copy saved from the
server (`curl http://localhost:8080/ > heat.html`) works from anywhere once a service address is typed into the form.
The source file in `src/main/resources` does not work by itself, because the server writes the planet and sign names
into the page as it sends it (`PageReference`).

The page has four tabs: **Dasha and transits**; **Tithi Pravesh** (`#tithi-pravesh`), the year chart beside the birth chart;
**Strength and vargas** (`#strength`), with the sixteen divisional charts, the birth panchanga, shadbala, ashtakavarga and the state of
each planet; and **Life events** (`#life`), the owner's events beside what ran then, and every Sade Sati. **Print or save as PDF**
prints the open tab. The Tithi Pravesh tab opens directly at http://localhost:8080/#tithi-pravesh. Its arrows step through the years and move the first tab's date with them.

## Presentation only

This module holds no astrology. `HeatServer` reads requests, asks `ChartReader` in jyotish-core and writes the answers
as JSON; the page draws them. Rules, weights, thresholds, which house a sign falls in, and words such as "tense" or
"hot" are all decided in jyotish-core. `PresentationOnlyTest` fails if the server reaches past `ChartReader` or the
page's script names a planet, sign or nakshatra.

## Endpoints

All take the birth as `date=YYYY-MM-DD&time=HH:MM[:SS]&tz=<IANA zone or +05:30>&lat=<N+>&lon=<E+>`. Latitude and
longitude are decimal degrees (`28.6167`, south and west negative) or degrees and minutes as horoscopes write them
(`28°37'N`, `28 37 N`, `28N37`, seconds optional). A plain `28.37` is always decimal, which is 28°22.2', not 28°37'.
`/api/natal` returns the place it used as `"place": {"lat": ..., "lon": ...}` in decimal degrees.

| Endpoint | Extra parameters | Returns |
|---|---|---|
| `GET /api/natal` | | birth instant (UTC), lagna (sign, degree, nakshatra, pada, vargottama, pushkara, gandanta), janma nakshatra with its nadi, twelve houses (sign and lords, primary lord first), nine planets (sign, house, nakshatra, pada, vargottama, pushkara, gandanta, natural and functional nature, dignity, houses owned), BAV and SAV, and `sources` for vargottama, pushkara and gandanta |
| `GET /api/dasha` | `depth` 1..3 (default 2) | Vimshottari periods with start and end instants; a year is the Sun's return to its place at birth |
| `GET /api/special-nakshatras` | | the special nakshatras counted from the lagna's nakshatra (`lagna`) and from the Moon's (`moon`): for each, its number in the count, the nakshatra, its house or houses, its lord, the planets in it, and the `significators` with the `basis` they were chosen on (`OCCUPANT`, `LORD` or `NODE_LORD`); and the `source` |
| `GET /api/tithi-pravesh` | `at` (date or instant) | the Tithi Pravesh year running then: `start` and `end` (`utc`, and `local` by the birthplace's clock), the start of the year before (`previous`, null in the first year), how the start was chosen (`choice`) and any other return passed over (`others`), the birth tithi, the lords of the day and hora it began in (`day`, null if no sunrise bounds that day), the weekday's lord with its house and sign (`dayLord`, null when `day` is), the `ruler` of the year (the hora lord) with the houses it owns and sits in and its dignity, and the year chart for the birthplace (`lagna` with its house in the birth chart, `houses` each with its `lords`, their house, sign and dignity, `planets`); and the `source` |
| *drishti* | | in `/api/natal` and `/api/tithi-pravesh`: for each planet, `graha` (house, distance, strength, whether full) and `rashi` (the houses its sign aspects) |
| `GET /api/panchanga` | | the birth's weekday, tithi, nakshatra, yoga and karana, and its hora |
| `GET /api/strength` | | `shadbala` of the seven (ratio, rupas, the six parts and their own parts, in virupas); `states` of the nine (combust, kartari, marana karaka, neecha bhanga, chara karaka roles); the Mahapurusha yogas; the karakamsa |
| `GET /api/vargas` | | the sixteen divisional charts: lagna, houses and planets by sign |
| `GET /api/sade-sati` | | every Sade Sati of a hundred years, with Saturn's stays in the 12th, 1st and 2nd from the Moon |
| `GET /api/events` | `name` only | the events kept for a saved chart, each with the periods, slow planets and Sade Sati phase of its time. Read from `events.tsv` beside the saved charts, which the server never writes; no CORS header |
| `GET /api/activation` | `at` (date or instant) | running MD/AD/PD, lord relations, per-house dasha and transit heat with reasons, transits |
| `GET /api/timeline` | `months` (default 1200) | per month from birth, per house: dasha activation, dasha heat, transit activation, transit heat |

### A couple

`GET /api/match/nadi` compares husband and wife by the nadis of their janma nakshatras. It takes two births, the same
parameters with `husband.` and `wife.` in front:

```
/api/match/nadi?husband.date=...&husband.time=...&husband.tz=...&husband.lat=...&husband.lon=...&wife.date=...&wife.time=...
```

```json
{ "husband": { "nakshatra": "UTTARA_ASHADHA", "nadi": "ANTYA" },
  "wife":    { "nakshatra": "SWATI",          "nadi": "ANTYA" },
  "balanced": false, "dominance": "WIFE", "effects": ["WASTE", "WHIMSICAL_ATTITUDES"],
  "source": { "author": "Sanjay Rath", "title": "Brihat Nakshatra", "edition": "ed. Chistabo, 2014",
              "section": "Naga Nadi", "pages": "15", "after": null,
              "text": "Sanjay Rath, Brihat Nakshatra (ed. Chistabo, 2014), \"Naga Nadi\", p. 15",
              "rule": "confirmed/nadi-dosha.md", "note": null } }
```

`source` cites the book the rule comes from. `text` is the citation in one line, `after` the older authority the book names,
`rule` the file where the rule was confirmed, and `note` says what in the answer is ours and not the book's. It is `Citation`
in jyotish-reference.

`dominance` is `HUSBAND`, `WIFE` or `CONTESTED`. For a balanced couple it is null and `effects` is empty. The result is
`NadiMatch` in jyotish-core, which has the rule and the wording of each effect.

### A family

`GET /api/match/taras` reads every member against every other by tara. It takes two or more births, with `husband.`, `wife.`,
`child.1.`, `child.2.` and so on in front:

```json
{ "members": [ { "role": "HUSBAND", "janma": { "nakshatra": "ASHLESHA", "nadi": "ANTYA" } }, ... ],
  "relations": [ { "from": 0, "to": 1, "tara": "KSHEMA", "manner": "CARING", "tone": "SUPPORTIVE", "childEffect": null }, ... ],
  "source": { "author": "Sanjay Rath", "section": "Navatara relationships", "pages": "42–45", "after": "Garga", ... } }
```

`from` and `to` are places in `members`: the relation says what `to` is to `from`. `childEffect` is null unless `to` is a
child. The result is `FamilyTaras` in jyotish-core.

## Saved charts

The page can keep birth details under a name: type a name next to the birth details and press Save; the
**Saved charts** list beside the title loads one, and the page reopens on the last one loaded on that device.

They are stored on the server in one tab-separated file, `PEOPLE_FILE` (default `~/.guravenamah/people.tsv`;
`deploy.sh` mounts `~/.guravenamah` into the container as `/data`), never in the repository.

| Endpoint | Parameters | Does |
|---|---|---|
| `GET /api/people` | | lists the saved charts, sorted by name |
| `POST /api/people` | form body: `name` and the birth fields | saves, or replaces the chart with that name (ignoring case); refused unless the chart can be built |
| `DELETE /api/people` | `name` | deletes it |

POST and DELETE need the header `X-GuraveNamah: 1`, and `/api/people` sends no CORS header, so other web pages
open in the same browser can neither read nor change the list. Anyone who can reach the port directly can read
it, so keep the server on a network you trust.

## Families

The **Individual / Family** switch beside the title changes the view. Individual is one chart. Family adds a husband, a
wife and any number of children above the same chart view:

- A member is a saved chart, or birth details typed into the form. **Show chart** puts that member in the view below.
- Husband and wife are compared by nadi (`GET /api/match/nadi`). Children show their own nakshatra and nadi.
- Everyone is read against everyone else by tara (`GET /api/match/taras`): a family of four gives 4 x 3 = 12 readings, three
  under each person.
- Both comparisons read the Moon's nakshatra at birth. The chart below it is read from the lagna, as in Individual.

A saved family is only a name and links to saved charts, in `families.tsv` beside `PEOPLE_FILE`; birth details are never
copied into it. **Save family** first saves any member who isn't saved yet.

| Endpoint | Parameters | Does |
|---|---|---|
| `GET /api/families` | | lists the saved families, sorted by name |
| `POST /api/families` | form body: `name`, and names of saved charts as `husband`, `wife`, `child.1`, `child.2`, ... | saves, or replaces the family with that name (ignoring case) |
| `DELETE /api/families` | `name` | deletes the family; its members' charts stay |

A chart that belongs to a saved family can't be deleted until it is taken out (409). The same header and CORS rules apply
as for `/api/people`.

## Private charts

Birth data of real people stays out of the repository. To print the most lit houses for a private chart:
`HEAT_CHART="1980-01-01,06:00,Asia/Kolkata,20.0,85.0" HEAT_DATES="2009-06-15,2024-02-15" mvn -pl jyotish-core test -Dtest=ActivationTest`.
