# performance/ — Gatling (Java)

**Independent** Gradle subproject (it does not touch the functional project's versions). Gatling 3.16.1 via the `io.gatling.gradle` 3.16.1 plugin.

```bash
./scripts/perf.sh --check        # ethical guard + SUT + tests, no traffic
./scripts/perf.sh smoke          # ~30 s
./scripts/perf.sh load           # ~2.5 min
./scripts/perf.sh stress         # disabled by default; the script enables it on purpose
./scripts/perf.sh smoke -Dslo.p95.ms=1   # MUST fail: proves the threshold has teeth
```
Directly with Gradle: `./gradlew -p performance gatlingRun --simulation com.maria.qaperf.SmokeSimulation --non-interactive`.
Reports: `performance/build/reports/gatling/<simulation>-<date>/index.html`.

Parameters (`-D`): `slo.p95.ms`, `slo.p99.ms`, `slo.error.percent`, `smoke.rate`, `smoke.seconds`, `load.rate`, `load.ramp.seconds`,
`load.steady.seconds`, `stress.*`, `spike.users`. See `PerfConfig.java` and `docs/performance/SLO_Y_LINEA_BASE.md`.
