#!/usr/bin/env bash
# Shuts the system down. With -v it also deletes the data (every start begins clean).
set -euo pipefail
cd "$(dirname "$0")/.."
docker compose --env-file .env down "${@:--v}"
