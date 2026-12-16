# rbp-local-sut — Restful-Booker-Platform on your machine, with a single command

Starts [Restful-Booker-Platform](https://github.com/mwinteringham/restful-booker-platform) (6 Java microservices + a Next.js front end)
inside Docker, **without installing JDK 26, Maven or Node**. It is the "own system under test" that functional, load and security tests need:
nobody else uses your dates (goodbye `409 Conflict`) and you can load it without bothering third parties.

## Requirements
- **Docker Desktop** open and in *Engine running* state (check with `docker info`).
- `git` and `curl` (they ship with macOS).
- ~4 GB of free RAM for Docker and an Internet connection the first time (it downloads images and Maven/npm dependencies).

## Usage
```bash
./scripts/verify.sh        # prepares → builds → starts → waits → checks → writes verify-report.txt
```
The first run takes **several minutes** (it builds 6 services and the web app). Later runs take much less.
When it finishes, the site is at **http://localhost:3003** (login `admin` / `password`).

```bash
SKIP_BUILD=1 ./scripts/verify.sh              # re-verify without rebuilding images
BASE_URL=http://localhost:3003 ./scripts/verify.sh --checks-only   # checks only
./scripts/down.sh                             # stop and delete data (clean start next time)
docker compose logs -f rbp-booking            # follow a service's logs
```

### What `verify.sh` checks
1. Docker, git and curl are available and the engine is responding.
2. Clones the official source into `.rbp-src` at the **pinned commit** (`.env`).
3. `docker compose up -d --build`.
4. The site answers 200 (up to 7 minutes).
5. API through the site: `GET /api/room`, `GET /api/branding`, login `admin/password` (`token` cookie), `POST /api/booking`
   with random far-away dates, and that the message **"You have a new booking!"** appears — the business rule behind `hybridBooking.feature`.

If something fails, read `verify-report.txt` (and `docker-build.log` for build problems).

## Decisions
| Decision | Why | Discarded alternative |
|---|---|---|
| Clone the official repo into `.rbp-src` at a pinned commit instead of copying it here | The project is **GPL-3.0**: this way its code is not redistributed and everyone builds the same thing | `latest` (would change silently) or vendoring the code |
| Build the JARs **inside** Docker (`Dockerfile.java-service`) | The repo requires JDK 26 + Maven 3.9.14 + Node 24 on your machine; this way you only need Docker | Install JDK 26/Node 24 locally (`build_locally.sh`) |
| A single Dockerfile parameterized by `SERVICE` | 6 services, same recipe: zero duplication | 6 nearly identical Dockerfiles |
| Runtime identical to the official Dockerfile (same variables and JVM) | Same behavior as the original project | A custom image with other settings |
| Front end built from the official sources with a **copy** of the `assets` Dockerfile (`docker/Dockerfile.assets`) | The official one starts from `node:24` (full Debian), which crashes with a segmentation fault (exit 139) on some Apple Silicon Docker setups; the copy pins `node:24-slim`, same Node major version | Using the official Dockerfile unchanged |
| Ports published only on `127.0.0.1` | The app ships with default credentials: it must not be visible on your network | `0.0.0.0` |
| Healthchecks on each service's `/actuator/health` | The repo already exposes them; the front end waits for all 6 to be healthy | Fixed `sleep`s |
| Port 3003 | It is the one the official README uses in local mode | 80 (may clash with other services) |

## License
This wrapper is configuration scripts. The Restful-Booker-Platform code is **not included**: it is downloaded from its official repository
(license **GPL-3.0**, see its `LICENSE`) when `scripts/setup.sh` runs.
