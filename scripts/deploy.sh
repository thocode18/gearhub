#!/usr/bin/env bash
set -euo pipefail
# Execute from the configured release directory on the VPS. Requires .env and compose.yaml.
backend=${1:?backend image with immutable SHA tag}; frontend=${2:?frontend image}; base=${3:?public HTTPS URL}
[[ "$backend" =~ ^ghcr.io/[a-z0-9._/-]+:[a-f0-9]{40}$ ]] || { echo 'Invalid backend image'; exit 2; }
[[ "$frontend" =~ ^ghcr.io/[a-z0-9._/-]+:[a-f0-9]{40}$ ]] || { echo 'Invalid frontend image'; exit 2; }
previous=''
[[ ! -f release.env ]] || previous=$(cat release.env)
printf 'BACKEND_IMAGE=%s\nFRONTEND_IMAGE=%s\n' "$backend" "$frontend" > candidate.env
docker compose --env-file .env --env-file candidate.env pull backend frontend
passed=false
if docker compose --env-file .env --env-file candidate.env up -d --no-build; then
  for attempt in $(seq 1 20); do if bash scripts/smoke.sh "$base"; then passed=true; break; fi; sleep 3; done
fi
if "$passed"; then
  [[ -z "$previous" ]] || printf '%s\n' "$previous" > previous.env
  cp candidate.env release.env
else
  docker compose logs --tail 200 backend frontend > deploy-failure.log
  if [[ -n "$previous" ]]; then
    printf '%s\n' "$previous" > rollback.env
    docker compose --env-file .env --env-file rollback.env up -d --no-build
    for attempt in $(seq 1 20); do if bash scripts/smoke.sh "$base"; then break; fi; sleep 3; done
    bash scripts/smoke.sh "$base"
  fi
  exit 1
fi
