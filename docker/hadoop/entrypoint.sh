#!/usr/bin/env bash
set -euo pipefail

export HADOOP_HOME="${HADOOP_HOME:-/opt/hadoop}"
export HADOOP_CONF_DIR="${HADOOP_CONF_DIR:-$HADOOP_HOME/etc/hadoop}"
export PATH="$HADOOP_HOME/bin:$HADOOP_HOME/sbin:$PATH"
export JAVA_HOME="${JAVA_HOME:-/opt/java/openjdk}"

LOG_DIR="$HADOOP_HOME/logs"
NAME_DIR="/var/lib/hadoop/hdfs/namenode"
DATA_DIR="/var/lib/hadoop/hdfs/datanode"

mkdir -p "$LOG_DIR" "$NAME_DIR" "$DATA_DIR"

if [ ! -d "$NAME_DIR/current" ]; then
  echo "Formatting NameNode metadata..."
  hdfs namenode -format -force -nonInteractive
fi

stop_all() {
  echo "Stopping Hadoop daemons..."
  mapred --daemon stop historyserver || true
  yarn --daemon stop nodemanager || true
  yarn --daemon stop resourcemanager || true
  hdfs --daemon stop datanode || true
  hdfs --daemon stop namenode || true
}

trap stop_all SIGTERM SIGINT

echo "Starting HDFS/YARN daemons..."
hdfs --daemon start namenode
hdfs --daemon start datanode
yarn --daemon start resourcemanager
yarn --daemon start nodemanager
mapred --daemon start historyserver

if command -v jps >/dev/null 2>&1; then
  jps
fi

# Keep container running while surfacing daemon logs.
shopt -s nullglob
log_files=("$LOG_DIR"/*.log)
if [ "${#log_files[@]}" -eq 0 ]; then
  touch "$LOG_DIR/hadoop-bootstrap.log"
  log_files=("$LOG_DIR/hadoop-bootstrap.log")
fi

tail -F "${log_files[@]}" &
TAIL_PID=$!

wait "$TAIL_PID"
