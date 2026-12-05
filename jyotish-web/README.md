# jyotish-web: dasha and transit heat viewer

One page and four REST endpoints. The page paints a North Indian chart in which each house has two shades:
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

Open http://localhost:8080/. Or with Docker: `docker build -f jyotish-web/Dockerfile -t guravenamah/jyotish-web .`
then `docker run -p 8080:8080 guravenamah/jyotish-web`.

Opened from anywhere else (a file or a hosted copy) the page shows a made-up sample chart, unless a service
address is typed into the form.

## Endpoints

All take the birth as `date=YYYY-MM-DD&time=HH:MM[:SS]&tz=<IANA zone or +05:30>&lat=<N+>&lon=<E+>`.

| Endpoint | Extra parameters | Returns |
|---|---|---|
| `GET /api/natal` | | birth instant (UTC), lagna, nine planets (sign, house, nakshatra, pada, natural and functional nature, dignity, houses owned), BAV and SAV |
| `GET /api/dasha` | `depth` 1..3 (default 2) | Vimshottari periods with start and end instants |
| `GET /api/activation` | `at` (date or instant) | running MD/AD/PD, lord relations, per-house dasha and transit heat with reasons, transits |
| `GET /api/timeline` | `months` (default 1200) | per month from birth, per house: dasha activation, dasha heat, transit activation, transit heat |

## Private charts

Birth data of real people stays out of the repository. To print the most lit houses for a private chart:
`HEAT_CHART="1980-01-01,06:00,Asia/Kolkata,20.0,85.0" HEAT_DATES="2009-06-15,2024-02-15" mvn -pl jyotish-core test -Dtest=ActivationTest`.
