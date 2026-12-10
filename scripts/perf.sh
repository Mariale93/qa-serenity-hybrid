#!/usr/bin/env bash
# Runs a Gatling simulation against the local SUT and writes perf-report.txt.
#
#   ./scripts/perf.sh smoke                      → ~30 s, 2 users/s
#   ./scripts/perf.sh load                       → ~2.5 min, ramp up to 20 users/s
#   ./scripts/perf.sh stress                     → stepped load (disabled by default: this script enables it on purpose)
#   ./scripts/perf.sh spike                      → sudden flood of users (same)
#   ./scripts/perf.sh smoke -Dslo.p95.ms=1       → proves the threshold has teeth (MUST fail)
#   ./scripts/perf.sh --check                    → pre-checks only, no traffic
#
# Any -Dproperty argument is forwarded to Gatling (see performance/src/main/java/.../PerfConfig.java).
# Compatible with bash 3.2 (macOS).
set -uo pipefail
cd "$(dirname "$0")/.."

PROFILE="${1:-smoke}"; [ $# -gt 0 ] && shift
BASE_URL="${BASE_URL:-http://localhost:3003}"
REPORT="perf-report.txt"; GLOG="perf-gradle.log"
: > "$REPORT"; : > "$GLOG"
log() { printf '%s\n' "$*" | tee -a "$REPORT"; }

case "$PROFILE" in
  smoke)  SIM="com.maria.qaperf.SmokeSimulation";  EXTRA="" ;;
  load)   SIM="com.maria.qaperf.LoadSimulation";   EXTRA="" ;;
  stress) SIM="com.maria.qaperf.StressSimulation"; EXTRA="-Dperf.stress.enabled=true" ;;
  spike)  SIM="com.maria.qaperf.SpikeSimulation";  EXTRA="-Dperf.stress.enabled=true" ;;
  --check) SIM=""; EXTRA="" ;;
  *) echo "Unknown profile: $PROFILE (smoke|load|stress|spike|--check)"; exit 2 ;;
esac

if [ -x ./gradlew ]; then GRADLE="./gradlew"; elif command -v gradle >/dev/null 2>&1; then GRADLE="gradle"; else
  echo "Neither gradle nor ./gradlew found"; exit 2; fi

log "perf — profile: $PROFILE · target: $BASE_URL · $(date '+%Y-%m-%d %H:%M:%S')"
log "Gradle: $($GRADLE --version 2>/dev/null | grep '^Gradle' | head -1) · $(java -version 2>&1 | head -1)"

# Ethical guard here as well: only localhost/127.0.0.1 unless ALLOWED_LOAD_TARGETS is set explicitly.
HOST=$(printf '%s' "$BASE_URL" | sed -E 's#^[a-zA-Z]+://([^/:]+).*#\1#')
ALLOWED="${ALLOWED_LOAD_TARGETS:-localhost,127.0.0.1}"
case ",$ALLOWED," in
  *",$HOST,"*) log "  ✔ target allowed ($HOST)";;
  *) log "  ✘ ETHICAL GUARD: '$HOST' is not in ALLOWED_LOAD_TARGETS ($ALLOWED). No traffic is sent."; exit 3;;
esac

code=$(curl -s -o /dev/null -w '%{http_code}' --max-time 10 "$BASE_URL/api/room" 2>/dev/null || echo 000)
if [ "$code" = "200" ]; then log "  ✔ SUT is up (/api/room → 200)"; else
  log "  ✘ the SUT is not responding ($code). Start it: cd sut && ./scripts/setup.sh && docker compose up -d --build"; exit 1; fi

log "  · subproject unit tests (ethical guard)"
if $GRADLE -p performance --console=plain test >> "$GLOG" 2>&1; then log "  ✔ ethical-guard tests green"; else
  log "  ✘ performance tests failed:"; grep -E "FAILED|Could not|What went wrong|> " "$GLOG" | head -15 | sed 's/^/      /' | tee -a "$REPORT"; exit 1; fi

[ -z "$SIM" ] && { log "RESULT: pre-checks OK (no traffic)."; exit 0; }

log "  · running $SIM"
# shellcheck disable=SC2086
$GRADLE -p performance --console=plain gatlingRun --simulation "$SIM" --non-interactive \
  -DbaseUrl="$BASE_URL" $EXTRA "$@" >> "$GLOG" 2>&1
RC=$?

log ""
log "Assertion results (SLO):"
grep -E "^\s*(Global|GET /api|> |.*(percentile|failed requests|successful requests).*(true|false))" "$GLOG" | grep -E "true|false" | sed 's/^/  /' | tee -a "$REPORT"
log ""
log "Request summary:"
grep -E "^\s*(> (request count|min|max|mean|std dev|response time|mean requests|OK|KO)|---- Global)" "$GLOG" | head -15 | sed 's/^/  /' | tee -a "$REPORT"

LAST=$(ls -dt performance/build/reports/gatling/*/ 2>/dev/null | head -1)
[ -n "$LAST" ] && log "HTML report: ${LAST}index.html"
if [ $RC -eq 0 ]; then log "RESULT: ✔ simulation and SLO green"; else
  log "RESULT: ✘ failed (code $RC): a threshold was exceeded or there was an error. This is EXPECTED if you used -Dslo...=1 or paused a service."
  grep -E "Exception|Could not|What went wrong|GUARD|disabled by default" "$GLOG" | head -8 | sed 's/^/      /' | tee -a "$REPORT"; fi
log "Full log: $GLOG"
exit $RC
