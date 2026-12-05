# GuraveNamah

Tools for Parashari (BPHS) chart work.

| Folder | What it is |
|---|---|
| [`ephemeris-service/`](ephemeris-service/) | Sidereal position service: the unmodified Astrodienst Swiss Ephemeris C library behind a small Java REST API |
| [`jyotish-core/`](jyotish-core/) | Parashari domain model: beans, BPHS rule tables, calculator interfaces and implementations |
| [`jyotish-web/`](jyotish-web/) | Dasha and transit heat viewer: a North Indian chart page over REST endpoints for natal details, Vimshottari periods, house activation and a lifetime timeline |
| [`docs/architecture.md`](docs/architecture.md) | Package structure and class diagrams |
| [`docs/verification.md`](docs/verification.md) | How the service's output was checked against the BPHS books, NASA JPL Horizons and the Indian Astronomical Ephemeris |

Build everything from the root: `ephemeris-service/native/build.sh`, then `mvn install`.

Later layers (remaining vargas, strength, dashas, scoring) build on `jyotish-core` and follow the
project's Parashari Rulebook and Planet Strength Model documents.
