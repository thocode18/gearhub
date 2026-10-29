#!/usr/bin/env bash
set -euo pipefail
umask 077
mkdir -p backups
stamp=$(date -u +%Y%m%dT%H%M%SZ)
# Use the image deployed on the VPS when creating the uploads helper container.
compose=(docker compose --env-file .env)
[[ ! -f release.env ]] || compose+=(--env-file release.env)
# Stop writes for a consistent database and image snapshot.
"${compose[@]}" stop backend
trap '"${compose[@]}" start backend' EXIT
"${compose[@]}" exec -T postgres sh -c 'pg_dump -U "$POSTGRES_USER" -d "$POSTGRES_DB" -Fc' > "backups/$stamp.dump"
"${compose[@]}" run --rm --no-deps --user root --entrypoint tar backend -C /data -czf - uploads > "backups/$stamp-uploads.tgz"
echo "Backup: backups/$stamp.dump and backups/$stamp-uploads.tgz"
