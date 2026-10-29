#!/usr/bin/env sh
set -eu
base=${1:?Usage: smoke.sh https://site.example}
curl -fsS --max-time 10 "$base/healthz" >/dev/null
curl -fsS --max-time 10 "$base/api/v1/products?size=1" | python3 -c 'import json,sys; x=json.load(sys.stdin); assert "items" in x and "total" in x'
curl -fsS --max-time 10 "$base/api/v1/auth/csrf" | python3 -c 'import json,sys; assert json.load(sys.stdin)["token"]'
echo 'Smoke test passed'
