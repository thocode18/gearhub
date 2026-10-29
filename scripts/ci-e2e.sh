#!/usr/bin/env bash
set -euo pipefail
export COMPOSE_PROJECT_NAME=gearhub-ci
[[ ! -f .env ]] || { echo 'Use a clean disposable CI checkout; .env already exists'; exit 2; }
umask 077
cp .env.example .env
python3 - <<'PY'
from pathlib import Path
import secrets
p=Path('.env'); s=p.read_text()
for key in ['POSTGRES_PASSWORD','BOOTSTRAP_PASSWORD','JWT_SECRET','ENCRYPTION_KEY']:
    import re
    s=re.sub(r'^'+key+r'=.*$',key+'='+secrets.token_urlsafe(32) if key.endswith('PASSWORD') else key+'='+__import__('base64').b64encode(secrets.token_bytes(32)).decode(),s,flags=re.M)
p.write_text(s.replace('PUBLIC_URL=http://localhost:8088','PUBLIC_URL=http://127.0.0.1:8088'))
PY
cleanup() { docker compose logs --no-color > ci-app.log; docker compose down -v; }
trap cleanup EXIT
docker compose up -d --build
for attempt in $(seq 1 60); do if curl -fsS http://127.0.0.1:8088/api/v1/products >/dev/null; then break; fi; sleep 3; done
bash scripts/smoke.sh http://127.0.0.1:8088
# A healthy catalog alone could conceal a broken Elasticsearch integration.
search_ready=false
for attempt in $(seq 1 60); do
  if curl -fsS 'http://127.0.0.1:8088/api/v1/search?q=keychorn' | python3 -c 'import json,sys; r=json.load(sys.stdin); sys.exit(0 if r["engine"]=="elasticsearch" and r["total"]>=2 else 1)'; then search_ready=true; break; fi
  sleep 2
done
"$search_ready" || { echo 'Elasticsearch indexing/search did not become ready'; exit 1; }
cd frontend
npx playwright install --with-deps chromium
E2E_BASE_URL=http://127.0.0.1:8088 npm run test:e2e
