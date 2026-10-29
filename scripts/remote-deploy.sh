#!/usr/bin/env bash
set -euo pipefail
environment=${1:?staging or demo}
case "$environment" in
 staging) host=${STAGING_HOST:?}; directory=${STAGING_DIRECTORY:?}; url=${STAGING_URL:?};;
 demo) host=${DEMO_HOST:?}; directory=${DEMO_DIRECTORY:?}; url=${DEMO_URL:?};;
 *) exit 2;;
esac
[[ "$host" =~ ^[a-zA-Z0-9_.@-]+$ && "$directory" =~ ^/opt/gearhub/(staging|demo)$ && "$url" =~ ^https://[a-zA-Z0-9.-]+$ ]] || { echo 'Invalid deployment target'; exit 2; }
sha=$(cat commit-sha.txt)
# known_hosts must be provisioned on the trusted agent. Never disable host key checking.
ssh -o StrictHostKeyChecking=yes "$host" "cd '$directory' && bash scripts/deploy.sh 'ghcr.io/$REGISTRY_NAMESPACE-api:$sha' 'ghcr.io/$REGISTRY_NAMESPACE-web:$sha' '$url'"
