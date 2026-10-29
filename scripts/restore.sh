#!/usr/bin/env bash
set -euo pipefail
dump=${1:?Usage: restore.sh dump-file new_database_name}
target=${2:?Provide a NEW database name, never the active database}
[[ "$target" =~ ^gearhub_restore_[a-z0-9_]+$ ]] || { echo 'Use a new gearhub_restore_* database'; exit 2; }
docker compose exec -T postgres sh -c 'createdb -U "$POSTGRES_USER" "$1"' sh "$target"
docker compose exec -T postgres sh -c 'pg_restore -U "$POSTGRES_USER" -d "$1" --no-owner --exit-on-error' sh "$target" < "$dump"
docker compose exec -T postgres sh -c 'psql -U "$POSTGRES_USER" -d "$1" -c "select count(*) from orders;"' sh "$target"
echo "Restored into $target. Validate data and images before switching any application."
