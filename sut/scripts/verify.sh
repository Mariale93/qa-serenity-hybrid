#!/usr/bin/env bash
# Prepares, builds, starts and VERIFIES Restful-Booker-Platform locally. Leaves a report in verify-report.txt.
#
#   ./scripts/verify.sh              → the whole process (the first time it takes several minutes: it builds 6 services + the web app)
#   SKIP_BUILD=1 ./scripts/verify.sh → does not rebuild images (if you already built them)
#   BASE_URL=http://localhost:3003 ./scripts/verify.sh --checks-only → checks only, against a system that is already up
#
# Compatible with bash 3.2 (the one on macOS): no associative arrays, no `mapfile`, no `date -d`.
set -uo pipefail
cd "$(dirname "$0")/.."
# shellcheck disable=SC1091
set -a; . ./.env; set +a

BASE_URL="${BASE_URL:-http://localhost:${RBP_UI_PORT:-3003}}"
REPORT="verify-report.txt"
UP_TIMEOUT="${UP_TIMEOUT:-420}"
PASS=0; FAIL=0
: > "$REPORT"

log()  { printf '%s\n' "$*" | tee -a "$REPORT"; }
ok()   { PASS=$((PASS+1)); log "  ✔ $*"; }
bad()  { FAIL=$((FAIL+1)); log "  ✘ $*"; }
step() { log ""; log "== $* =="; }

http_code() { curl -s -o /dev/null -w '%{http_code}' --max-time 15 "$@" 2>/dev/null || echo "000"; }

CHECKS_ONLY=0
[ "${1:-}" = "--checks-only" ] && CHECKS_ONLY=1

log "Local Restful-Booker — verification  ($(date '+%Y-%m-%d %H:%M:%S'))"
log "Pinned commit: ${RBP_COMMIT}"
log "URL: ${BASE_URL}"

if [ "$CHECKS_ONLY" -eq 0 ]; then
  step "1) Requirements"
  for bin in docker git curl; do
    if command -v "$bin" >/dev/null 2>&1; then ok "$bin available"; else bad "$bin is missing"; fi
  done
  if docker info >/dev/null 2>&1; then ok "the Docker engine responds"
  else bad "Docker is not responding: open Docker Desktop and wait for 'Engine running'"; fi
  if docker compose version >/dev/null 2>&1; then ok "docker compose available"; else bad "docker compose is missing"; fi
  [ "$FAIL" -gt 0 ] && { log ""; log "RESULT: CANNOT CONTINUE (requirements). Fix them and run again."; exit 2; }

  step "2) Official source code"
  if ./scripts/setup.sh >>"$REPORT" 2>&1; then ok "source cloned into .rbp-src"; else bad "scripts/setup.sh failed (see verify-report.txt)"; exit 2; fi

  step "3) Build and start (can take several minutes the first time)"
  if [ "${SKIP_BUILD:-0}" = "1" ]; then BUILD_FLAG=""; else BUILD_FLAG="--build"; fi
  if docker compose --env-file .env up -d $BUILD_FLAG > docker-build.log 2>&1; then
    ok "docker compose up finished"
  else
    bad "docker compose up failed. Last relevant lines (full log in docker-build.log):"
    grep -vE 'npm warn|^#[0-9]+ [0-9.]+ ' docker-build.log | tail -30 | sed 's/^/      /' | tee -a "$REPORT"
    exit 2
  fi

  step "4) Wait for the site to respond (up to ${UP_TIMEOUT}s)"
  waited=0
  while [ "$waited" -lt "$UP_TIMEOUT" ]; do
    code="$(http_code "${BASE_URL}/")"
    [ "$code" = "200" ] && break
    sleep 5; waited=$((waited+5))
  done
  if [ "$code" = "200" ]; then ok "the site answered 200 after ${waited}s"
  else
    bad "the site did not answer 200 (last code: ${code}). Container status:"
    docker compose --env-file .env ps 2>&1 | tee -a "$REPORT" | sed 's/^/      /'
    exit 3
  fi
fi

step "5) API checks (through the site, just like the tests will do)"
# Routes WITHOUT a trailing slash: Next.js redirects (308) /api/room/ -> /api/room, and the front end calls them that way too.

code="$(http_code "${BASE_URL}/api/room")"
[ "$code" = "200" ] && ok "GET /api/room → 200" || bad "GET /api/room → ${code} (expected 200)"

code="$(http_code "${BASE_URL}/api/branding")"
[ "$code" = "200" ] && ok "GET /api/branding → 200" || bad "GET /api/branding → ${code} (expected 200)"

HDR="$(mktemp)"; RESP="$(mktemp)"
trap 'rm -f "$HDR" "$RESP"' EXIT
login_code="$(curl -s -o "$RESP" -D "$HDR" -w '%{http_code}' --max-time 15 \
  -H 'Content-Type: application/json' \
  -d '{"username":"admin","password":"password"}' "${BASE_URL}/api/auth/login" 2>/dev/null || echo 000)"
if [ "$login_code" = "200" ] && grep -q '"token"[[:space:]]*:[[:space:]]*"[^"]\{8,\}"' "$RESP"; then
  ok "POST /api/auth/login (admin/password) → 200 and returns {\"token\":\"…\"} in the body (the front end then stores the 'token' cookie)"
else
  bad "login → ${login_code} or no 'token' in the body. Headers: $(tr '\r\n' '  ' < "$HDR" | head -c 500) | Body: $(head -c 200 "$RESP")"
fi

# Far-away random dates, pure bash arithmetic (portable): year 2040-2079, month 1-12, day 1-25, 2-night stay.
Y=$((2040 + RANDOM % 40)); M=$((1 + RANDOM % 12)); D=$((1 + RANDOM % 25))
CHECKIN="$(printf '%04d-%02d-%02d' "$Y" "$M" "$D")"
CHECKOUT="$(printf '%04d-%02d-%02d' "$Y" "$M" "$((D+2))")"
SUFFIX="$RANDOM"
BOOKING_BODY="{\"roomid\":1,\"firstname\":\"Verify\",\"lastname\":\"Local${SUFFIX}\",\"depositpaid\":true,\"email\":\"verify${SUFFIX}@example.com\",\"phone\":\"3001234567${SUFFIX}\",\"bookingdates\":{\"checkin\":\"${CHECKIN}\",\"checkout\":\"${CHECKOUT}\"}}"
bcode="$(curl -s -o "$RESP" -w '%{http_code}' --max-time 20 -H 'Content-Type: application/json' \
  -d "$BOOKING_BODY" "${BASE_URL}/api/booking" 2>/dev/null || echo 000)"
BOOKING_ID="$(sed -n 's/.*"bookingid"[[:space:]]*:[[:space:]]*\([0-9][0-9]*\).*/\1/p' "$RESP" | head -n1)"
if { [ "$bcode" = "200" ] || [ "$bcode" = "201" ]; } && [ -n "$BOOKING_ID" ]; then
  ok "POST /api/booking → ${bcode}, bookingid=${BOOKING_ID} (${CHECKIN} → ${CHECKOUT})"
else
  bad "POST /api/booking → ${bcode}, no bookingid. Response: $(head -c 300 "$RESP")"
fi

# The business rule behind the Gherkin scenario: a booking generates the message "You have a new booking!". It may take a moment.
found=0; tries=0
while [ "$tries" -lt 10 ]; do
  if curl -s --max-time 15 "${BASE_URL}/api/message" 2>/dev/null | grep -q "You have a new booking!"; then found=1; break; fi
  sleep 2; tries=$((tries+1))
done
[ "$found" -eq 1 ] && ok "GET /api/message contiene 'You have a new booking!' (the basis of hybridBooking.feature)" \
                   || bad "the message 'You have a new booking!' did not appear in /api/message after ~20s"

log ""
log "RESULT: ${PASS} checks OK, ${FAIL} failed."
if [ "$FAIL" -eq 0 ]; then
  log "Local Restful-Booker is ready → ${BASE_URL}   (login: admin / password)"
  exit 0
fi
log "See verify-report.txt for diagnostics."
exit 1
