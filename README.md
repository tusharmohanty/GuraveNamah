# GuraveNamah

Tools for Parashari (BPHS) chart work.

| Folder | What it is |
|---|---|
| [`ephemeris-service/`](ephemeris-service/) | Sidereal position service: the unmodified Astrodienst Swiss Ephemeris C library behind a small Java REST API |
| [`jyotish-reference/`](jyotish-reference/) | The planets, signs, nakshatras and weekdays, with their names, lords, nadis, tattvas and taras: the one reference the other modules use |
| [`jyotish-core/`](jyotish-core/) | Parashari domain model: beans, BPHS rule tables, calculator interfaces and implementations |
| [`jyotish-web/`](jyotish-web/) | Dasha and transit heat viewer: a North Indian chart page over REST endpoints for natal details, Vimshottari periods, house activation and a lifetime timeline |
| [`docs/architecture.md`](docs/architecture.md) | Package structure and class diagrams |
| [`docs/verification.md`](docs/verification.md) | How the service's output was checked against the BPHS books, NASA JPL Horizons and the Indian Astronomical Ephemeris |

## Deploy the heat viewer

From a fresh clone, one command builds and starts the dasha and transit heat viewer:

```
git clone https://github.com/tusharmohanty/GuraveNamah.git
cd GuraveNamah
./deploy.sh
```

Then open `http://<machine>:8080/` in a browser (on an iPad, use the machine's IP address on the same network).

- With Docker installed, the script builds the image (Swiss Ephemeris from its pinned source, Maven build and
  all tests) and runs it as the container `guravenamah-heat`, restarting with the machine. The first build takes
  a few minutes.
- Without Docker, it falls back to `java -jar`. That needs JDK 21, Maven, gcc, git and curl. The process runs in
  the background, with its log in `.run/jyotish-web.log`.

| Option | What it does |
|---|---|
| `--port 9090` | listen on another port (default 8080, or `$PORT`) |
| `--docker` / `--java` | force one mode |
| `--skip-tests` | java mode: build without the test suite |
| `--status` | show what is running |
| `--stop` | stop it |

Birth details saved by name in the viewer are kept in `~/.guravenamah/people.tsv` on the machine running it (outside the
repository, kept across redeploys). Anyone on the same network who can open the viewer can also read that list.

Run `./deploy.sh` again after `git pull` to redeploy. The endpoints are listed in [`jyotish-web/README.md`](jyotish-web/README.md).

## Build

Build everything from the root: `ephemeris-service/native/build.sh`, then `mvn install`.

Later layers (remaining vargas, strength, dashas, scoring) build on `jyotish-core` and follow the
project's Parashari Rulebook and Planet Strength Model documents.
