#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

SERVICE="hadoop"
for attempt in {1..30}; do
  if docker compose exec -T "$SERVICE" hdfs dfs -mkdir -p /user/hadoop/input /user/hadoop/output >/dev/null 2>&1; then
    break
  fi
  sleep 2
done

docker compose exec -T "$SERVICE" hdfs dfs -mkdir -p /user/hadoop/input /user/hadoop/output

echo "Initialized HDFS paths: /user/hadoop/input /user/hadoop/output"
