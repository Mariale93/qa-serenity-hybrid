# Shift-left performance — SLOs and baseline

## Order of work (no skipping)
1. **SLI/SLO first** (this page) → 2. **thresholds in code** that fail the build (`BaseSimulation.sloAssertions`) → 3. **scenarios** → 4. **measure the baseline** → 5. **CI**.

## SLO thresholds
| Indicator | Local threshold | CI threshold | Where it is defined |
|---|---|---|---|
| p95 latency (global and per request) | < 100 ms | < 300 ms | `-Dslo.p95.ms` |
| p99 latency (global) | < 150 ms | < 600 ms | `-Dslo.p99.ms` |
| Error rate | ≤ 1 % | ≤ 1 % | `-Dslo.error.percent` |
| Successful traffic | > 0 requests | > 0 requests | fixed |

Local defaults live in `PerfConfig`; CI overrides them through `-D` flags in `ci.yml` because shared runners are slower and noisier than a dedicated laptop.
They were set from the smoke baseline below (about 3× the worst observed p95 locally; looser in CI). The load profile has **not** been baselined yet.

## How to set the baseline (first time, and whenever the SUT changes)
1. A machine without other heavy workloads; `docker compose ps` with everything *healthy*.
2. Run `./scripts/perf.sh smoke` **5 times** and `./scripts/perf.sh load` **3 times**.
3. Record each run's p95/p99 in the table below (they are in the HTML report and in `perf-report.txt`).
4. Set the threshold to roughly **1.5–3× the worst observed p95** (margin against noise, yet able to detect real degradation) and repeat one run to confirm.
5. When you change machine or SUT commit, repeat the procedure.

| Date | Profile | p95 (ms) | p99 (ms) | Error % | Machine / SUT commit |
|---|---|---|---|---|---|
| 2026-12-04 | smoke (5 runs) | 27–31 | 33–54 | 0 | MacBook, local Docker |
| _pending_ | load | | | | |

## Levels and when they run
| Level | Question it answers | When | Default state |
|---|---|---|---|
| Smoke | Does it still meet the SLO under light load? | every PR (CI) | enabled |
| Load | Does it meet it under sustained realistic traffic? | nightly (CI) / on demand | enabled |
| Stress | Where does it break when load rises in steps? | manual, local | **disabled** (`-Dperf.stress.enabled=true`) |
| Spike | Does it withstand a sudden flood and recover? | manual, local | **disabled** |
| Soak (endurance) | Does it degrade over hours of load (leaks)? | future | not implemented |

## Ethical guard
`ALLOWED_LOAD_TARGETS` (default `localhost,127.0.0.1`). If the target is not on the list, the simulation **aborts before sending any traffic**
(`AllowedTargets`, covered by unit tests) and `scripts/perf.sh` checks it as well. Never point load at third-party sites.

## How to prove the threshold has teeth (module DoD)
1. **Quick:** `./scripts/perf.sh smoke -Dslo.p95.ms=1` → **must fail** (no server answers in 1 ms).
2. **Real:** `cd sut && docker compose pause rbp-room`, then `./scripts/perf.sh smoke` → failed requests > 1 % → **must fail**; afterwards `docker compose unpause rbp-room`.
3. **Control:** without touching anything, `./scripts/perf.sh smoke` → must pass.

## Reading a report (by level)
- **Junior:** *p50* = what the typical person experiences; *p95* = the worst 5 %; *p99* = the worst 1 %. Averages hide the bad cases.
- **Mid-level:** *error rate* and *latency* are read together: a nice p95 with 20 % errors is a broken system that fails fast.
- **Senior:** the **open** model (users per second, like Gatling `injectOpen`) reflects real traffic that does not wait; the **closed** model (N concurrent users) throttles itself when the system slows down and hides saturation. This project uses the open model.
