# Ephemeris service

Sidereal (Lahiri by default) planet positions, Rahu/Ketu, lagna and house cusps as JSON.

* **Engine:** the official [Astrodienst Swiss Ephemeris](https://github.com/aloistr/swisseph) C source,
  release **v2.10.04** (commit `06678c78`, 1 Dec 2026), compiled unmodified. The tag and commit are pinned in
  [`native/swisseph.version`](native/swisseph.version); `native/build.sh` refuses to build any other commit or a
  modified tree.
* **Data:** the JPL-based compressed files `sepl_18.se1` (planets) and `semo_18.se1` (Moon), covering
  1800–2399 CE. Requests outside that range return HTTP 422 instead of silently falling back to a less accurate
  ephemeris.
* **Java:** plain JDK 21. The only runtime dependency is this repository's `jyotish-reference`, which names the planets,
  signs and nakshatras. A thin JNI bridge ([`native/swe_jni.c`](native/swe_jni.c))
  only passes arguments through; all astronomy is done by the Swiss Ephemeris.

## Build and test natively

Needs a C compiler, git, JDK 21 and Maven.

```sh
ephemeris-service/native/build.sh             # clones the pinned release into build/native, builds libswejni.so (.dylib on macOS), copies .se1 files
mvn -pl ephemeris-service -am package         # from the repository root: builds jyotish-reference too, runs the tests against build/native
cd ephemeris-service
SWE_LIB=build/native/libswejni.so SWE_EPHE_PATH=build/native/ephe java -jar target/ephemeris-service-0.1.0.jar
```

On macOS use `libswejni.dylib` in `SWE_LIB`; `mvn package` picks the right name for the tests by itself.

## Docker

```sh
docker build -f ephemeris-service/Dockerfile -t guravenamah/ephemeris-service .    # from the repository root
docker run -p 8080:8080 guravenamah/ephemeris-service
```

The image build runs the full test suite against the freshly compiled library.

## API

`GET /chart`

| Parameter | Required | Meaning |
|---|---|---|
| `date` | yes | `YYYY-MM-DD` (Gregorian) |
| `time` | yes | `HH:MM` or `HH:MM:SS`, local clock time |
| `tz` | yes | IANA zone such as `Asia/Kolkata` (applies historical offsets, e.g. the +6:30 war time of 1942–45), a fixed offset such as `+05:30` (URL-encode the `+` as `%2B`), or `LMT` for local mean time from the longitude |
| `lat`, `lon` | yes | decimal degrees, north and east positive |
| `ayanamsa` | no | `LAHIRI` (default), `LAHIRI_ICRC`, `LAHIRI_1940`, `LAHIRI_VP285`, `TRUE_CHITRA`, `RAMAN`, `KRISHNAMURTI` |
| `node` | no | `mean` (default) or `true` Rahu |
| `houses` | no | Swiss Ephemeris house letter: `W` whole sign (default), `P` Placidus, `S` Sripati, ... |

Example:

```sh
curl 'http://localhost:8080/chart?date=1944-05-21&time=19:01:15&tz=Asia/Kolkata&lat=13.6667&lon=79.3333'
```

Response (shortened):

```json
{
  "utc": "1944-05-21T12:31:15Z",
  "utcOffset": "+06:30:00",
  "ayanamsa": {"name": "LAHIRI", "degrees": 23.07583187, "dms": "23°04'33\""},
  "nodeType": "mean",
  "lagna": {"longitude": 210.743925, "sign": "Scorpio", "degreeInSign": 0.743925, "nakshatra": "Vishakha", "pada": 4, ...},
  "planets": [
    {"name": "Sun", "longitude": 37.231788, "sign": "Taurus", "rashi": "Vrishabha", "dms": "7°13'54\"",
     "nakshatra": "Krittika", "nakshatraLord": "Sun", "pada": 4, "navamsaSign": "Pisces",
     "speed": 0.961874, "retrograde": false, "latitude": -0.000177, "distanceAu": 1.01241905, "tropicalLongitude": 60.30762},
    ...
    {"name": "Rahu", ...}, {"name": "Ketu", ...}
  ],
  "houses": {"system": "W", "cusps": [{"house": 1, "longitude": 210.0, "sign": "Scorpio"}, ...], "mc": 120.774535}
}
```

* Longitudes are sidereal degrees 0–360; `tropicalLongitude` is the raw apparent geocentric value.
* `speed` is degrees per day; `retrograde` is `speed < 0`. Rahu and Ketu (mean node) are always retrograde.
* Ketu is Rahu + 180°.

`GET /health` returns the Swiss Ephemeris version.

Errors are JSON `{"error": "..."}` with HTTP 400 (bad input) or 422 (outside the ephemeris range).

## Licence

The Swiss Ephemeris is dual-licensed: AGPL-3.0 or the Astrodienst professional licence. Linking it into this
service means the service is covered by the AGPL if it is distributed or offered to others over a network,
unless a professional licence is bought. For private use nothing further is needed.
