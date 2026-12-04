# GuraveNamah

Tools for Parashari (BPHS) chart work.

| Folder | What it is |
|---|---|
| [`ephemeris-service/`](ephemeris-service/) | Sidereal position service: the unmodified Astrodienst Swiss Ephemeris C library behind a small Java REST API |
| [`docs/verification.md`](docs/verification.md) | How the service's output was checked against the BPHS books, NASA JPL Horizons and the Indian Astronomical Ephemeris |

Later layers (nakshatra details, vargas, strength scoring) build on the position service and follow the
project's Parashari Rulebook and Planet Strength Model documents.
