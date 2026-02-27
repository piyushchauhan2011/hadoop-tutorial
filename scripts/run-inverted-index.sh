#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

SERVICE="hadoop"
JAR_PATH_IN_HOST="$ROOT_DIR/examples/target/hadoop-examples-1.0.0-shaded.jar"
CONTAINER_JAR="/tmp/hadoop-examples.jar"
INPUT_LOCAL="/workspace/input/book.txt"
INPUT_HDFS="/user/hadoop/input/book.txt"
OUTPUT_HDFS="/user/hadoop/output/inverted-index"

wait_for_hdfs() {
  for _ in {1..30}; do
    if docker compose exec -T "$SERVICE" hdfs dfsadmin -safemode leave >/dev/null 2>&1; then
      return 0
    fi
    sleep 2
  done
  echo "HDFS is not ready after waiting."
  exit 1
}

if [ ! -f "$JAR_PATH_IN_HOST" ]; then
  echo "Missing JAR: $JAR_PATH_IN_HOST"
  echo "Run scripts/build-examples.sh first."
  exit 1
fi

CONTAINER_ID="$(docker compose ps -q "$SERVICE")"
if [ -z "$CONTAINER_ID" ]; then
  echo "Hadoop container is not running. Run scripts/setup.sh first."
  exit 1
fi

docker cp "$JAR_PATH_IN_HOST" "$CONTAINER_ID:$CONTAINER_JAR"

wait_for_hdfs
docker compose exec -T "$SERVICE" hdfs dfs -rm -r -f "$OUTPUT_HDFS" || true
docker compose exec -T "$SERVICE" hdfs dfs -rm -f "$INPUT_HDFS" || true
docker compose exec -T "$SERVICE" hdfs dfs -put "$INPUT_LOCAL" "$INPUT_HDFS"
docker compose exec -T "$SERVICE" hadoop jar "$CONTAINER_JAR" com.example.hadoop.InvertedIndex "$INPUT_HDFS" "$OUTPUT_HDFS"
docker compose exec -T "$SERVICE" hdfs dfs -cat "$OUTPUT_HDFS/part-r-00000"
