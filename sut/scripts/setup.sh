#!/usr/bin/env bash
# Clones the official Restful-Booker-Platform source into .rbp-src, at the commit pinned in .env.
# Idempotent: if it is already at that commit, it does nothing.
set -euo pipefail
cd "$(dirname "$0")/.."
# shellcheck disable=SC1091
set -a; . ./.env; set +a

command -v git >/dev/null 2>&1 || { echo "ERROR: git is missing."; exit 1; }

if [ -d .rbp-src/.git ] && [ "$(git -C .rbp-src rev-parse HEAD 2>/dev/null || true)" = "$RBP_COMMIT" ]; then
  echo "[setup] .rbp-src is already at ${RBP_COMMIT:0:10}. Nothing to do."
  exit 0
fi

echo "[setup] Cloning ${RBP_REPO_URL} @ ${RBP_COMMIT:0:10} ..."
rm -rf .rbp-src
mkdir -p .rbp-src
git -C .rbp-src init -q
git -C .rbp-src remote add origin "$RBP_REPO_URL"
git -C .rbp-src fetch -q --depth 1 origin "$RBP_COMMIT"
git -C .rbp-src checkout -q FETCH_HEAD
echo "[setup] Done: $(git -C .rbp-src rev-parse --short HEAD)"
