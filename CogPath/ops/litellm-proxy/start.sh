#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
if [[ ! -f "$SCRIPT_DIR/.env" ]]; then
  echo "Missing $SCRIPT_DIR/.env; create it from .env.example first." >&2
  exit 1
fi
set -a
source "$SCRIPT_DIR/.env"
set +a
export NO_PROXY="${NO_PROXY:-},127.0.0.1,localhost,${PROXY_BIND_HOST:-172.20.0.1}"
export no_proxy="$NO_PROXY"
docker compose --env-file "$SCRIPT_DIR/.env" -f "$SCRIPT_DIR/docker-compose.yml" up -d db
cd "$SCRIPT_DIR"
exec conda run --no-capture-output -n litellm-proxy litellm \
  --config "$SCRIPT_DIR/config.yaml" \
  --host "${PROXY_BIND_HOST:-172.20.0.1}" --port 4000
