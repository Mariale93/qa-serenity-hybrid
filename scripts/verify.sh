#!/usr/bin/env bash
#
#   ./scripts/verify.sh              → environment + compilation + unit/ArchUnit tests + scenarios (if the SUT is up)
#   ./scripts/verify.sh --no-e2e     → only what needs NO SUT and no browser
#   ./scripts/verify.sh --headed     → scenarios open a visible Chrome (headless by default)
#   BASE_URL=http://localhost:3003 ./scripts/verify.sh
#
# Compatible with bash 3.2 (the one on macOS).
set -uo pipefail
cd "$(dirname "$0")/.."

BASE_URL="${BASE_URL:-http://localhost:3003}"
REPORT="verify-report.txt"
GRADLE_LOG="verify-gradle.log"
PASS=0; FAIL=0; SKIP=0
NO_E2E=0; HEADLESS=true
for arg in "$@"; do
  case "$arg" in
    --no-e2e) NO_E2E=1 ;;
    --headed) HEADLESS=false ;;
  esac
done
: > "$REPORT"; : > "$GRADLE_LOG"

log()  { printf '%s\n' "$*" | tee -a "$REPORT"; }
ok()   { PASS=$((PASS+1)); log "  ✔ $*"; }
bad()  { FAIL=$((FAIL+1)); log "  ✘ $*"; }
skip() { SKIP=$((SKIP+1)); log "  – $*"; }
step() { log ""; log "== $* =="; }
http_code() { curl -s -o /dev/null -w '%{http_code}' --max-time 15 "$@" 2>/dev/null || echo "000"; }

# Sums an attribute (tests, failures, errors, skipped) over all result XML files in a directory.
sum_attr() { # $1=dir $2=attribute
  local total=0 n f
  for f in "$1"/TEST-*.xml; do
    [ -f "$f" ] || continue
    n=$(grep -o "<testsuite [^>]*" "$f" | head -1 | grep -o " $2=\"[0-9]*\"" | head -1 | grep -o '[0-9]*')
    total=$((total + ${n:-0}))
  done
  echo "$total"
}

log "qa-serenity-hybrid — verification  ($(date '+%Y-%m-%d %H:%M:%S'))"
log "SO: $(uname -srm)"

step "1) Environment"
if command -v java >/dev/null 2>&1; then
  JV=$(java -version 2>&1 | head -1)
  MAJOR=$(java -version 2>&1 | head -1 | sed -E 's/.*version "([0-9]+)(\.[0-9]+)?.*/\1/')
  log "  java: $JV"
  if [ "${MAJOR:-0}" -ge 17 ] 2>/dev/null; then ok "JDK $MAJOR (compiled with --release 17)"; else bad "JDK 17 or higher is required (you have: ${MAJOR:-unknown})"; fi
else
  bad "'java' is not on the PATH"
fi

if [ -x ./gradlew ]; then GRADLE="./gradlew"; ok "using ./gradlew"
elif command -v gradle >/dev/null 2>&1; then GRADLE="gradle"; ok "using system gradle: $(gradle --version 2>/dev/null | grep '^Gradle' | head -1)"
else GRADLE=""; bad "neither gradle nor ./gradlew found. Install Gradle (brew install gradle) and run: gradle wrapper --gradle-version 8.14.3"; fi

if [ -d "/Applications/Google Chrome.app" ] || command -v google-chrome >/dev/null 2>&1 || command -v chromium >/dev/null 2>&1; then
  ok "Chrome installed"
else
  skip "Chrome not found (the @hybrid scenarios need it)"
fi

if [ -z "$GRADLE" ] || [ "$FAIL" -gt 0 ]; then
  log ""; log "RESULT: missing requirements. Fix them and try again."; exit 1
fi

step "2) Compilation (main + test)"
if $GRADLE --console=plain compileJava compileTestJava >> "$GRADLE_LOG" 2>&1; then
  ok "compiles"
else
  bad "does not compile. Last relevant lines:"
  grep -E "error:|FAILED|What went wrong|Could not|> " "$GRADLE_LOG" | head -25 | sed 's/^/      /' | tee -a "$REPORT"
  log ""; log "RESULT: ✘ compilation failed (full log: $GRADLE_LOG)"; exit 1
fi

step "3) Unit tests + architecture rules (ArchUnit) — need no SUT and no browser"
if $GRADLE --console=plain test >> "$GRADLE_LOG" 2>&1; then
  ok "unit and architecture tests green"
else
  bad "unit/architecture tests failed:"
  grep -E "FAILED|AssertionError|Architecture Violation|Rule '" "$GRADLE_LOG" | head -20 | sed 's/^/      /' | tee -a "$REPORT"
fi
UT=$(sum_attr build/test-results/test tests); UF=$(( $(sum_attr build/test-results/test failures) + $(sum_attr build/test-results/test errors) ))
log "  executed: $UT · failed: $UF"

if [ "$NO_E2E" -eq 1 ]; then
  step "4) Gherkin scenarios"; skip "skipped because of --no-e2e"
else
  step "4) SUT (local Restful-Booker) at $BASE_URL"
  SUT_UP=1
  c=$(http_code "$BASE_URL/");            if [ "$c" = "200" ]; then ok "site answers 200"; else bad "the site answers $c (did you start sut/? cd sut && ./scripts/setup.sh && docker compose up -d --build)"; SUT_UP=0; fi
  c=$(http_code "$BASE_URL/api/room");    if [ "$c" = "200" ]; then ok "/api/room → 200"; else bad "/api/room → $c"; SUT_UP=0; fi

  step "5) Gherkin scenarios (Serenity + Cucumber) — headless.mode=$HEADLESS"
  if [ "$SUT_UP" -eq 0 ]; then
    skip "skipped: the SUT is not responding"
  else
    if $GRADLE --console=plain cucumber -DbaseUrl="$BASE_URL" -Dheadless.mode="$HEADLESS" >> "$GRADLE_LOG" 2>&1; then
      ok "scenarios green"
    else
      bad "scenarios failed:"
      grep -E "FAILED|Scenario|Login bypass|did not appear|AssertionError|IllegalState|Exception" "$GRADLE_LOG" | head -25 | sed 's/^/      /' | tee -a "$REPORT"
    fi
    CT=$(sum_attr build/test-results/cucumber tests); CF=$(( $(sum_attr build/test-results/cucumber failures) + $(sum_attr build/test-results/cucumber errors) ))
    log "  scenarios executed: $CT · failed: $CF"
    [ -d build/serenity ] && log "  Serenity results (JSON): build/serenity"
    log "  readable report: gradle allureServe   (or gradle allureReport)"
  fi
fi

log ""
if [ "$FAIL" -eq 0 ]; then log "RESULT: ✔ all green  (✔ $PASS · ✘ $FAIL · – $SKIP)"; else log "RESULT: ✘ there are failures  (✔ $PASS · ✘ $FAIL · – $SKIP)."; fi
log "Full Gradle log: $GRADLE_LOG"
[ "$FAIL" -eq 0 ]
