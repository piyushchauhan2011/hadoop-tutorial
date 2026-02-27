# Hadoop Tutorial (Docker + Maven + Java)

This project gives you a local Hadoop learning environment with:
- Single-node pseudo-distributed Hadoop in Docker Compose
- Custom Dockerfile that downloads and verifies Apache Hadoop
- Java MapReduce examples with Maven (`WordCount`, `InvertedIndex`)
- JUnit tests, including a mini-cluster smoke test
- Bash task scripts for setup, run, logs, teardown, and cleanup

## Project Structure

```text
.
├── compose.yaml
├── docker/hadoop/
│   ├── Dockerfile
│   ├── entrypoint.sh
│   └── conf/
├── scripts/
├── examples/
│   ├── pom.xml
│   └── src/
└── data/input/book.txt
```

## Prerequisites

- Docker + Docker Compose plugin
- Java 21+
- Maven 3.9+

## Quick Start

1. Setup Hadoop container and HDFS directories:

```bash
scripts/setup.sh
```

2. Build Java examples:

```bash
scripts/build-examples.sh
```

3. Run WordCount:

```bash
scripts/run-wordcount.sh
```

4. Run Inverted Index:

```bash
scripts/run-inverted-index.sh
```

## UI Endpoints

- NameNode UI: http://127.0.0.1:9870
- DataNode UI: http://127.0.0.1:9864
- YARN ResourceManager UI: http://127.0.0.1:8088
- JobHistory UI: http://127.0.0.1:19888

If `localhost` fails with connection reset on your OS/browser, use `127.0.0.1` to force IPv4 loopback.

## Scripts

- `scripts/setup.sh`: validates tools, creates `.env`, starts stack, initializes HDFS
- `scripts/up.sh`: `docker compose up -d --build`
- `scripts/init-hdfs.sh`: creates `/user/hadoop/input` and `/user/hadoop/output`
- `scripts/build-examples.sh`: `mvn clean package`
- `scripts/run-wordcount.sh`: uploads input and runs `com.example.hadoop.WordCount`
- `scripts/run-inverted-index.sh`: uploads input and runs `com.example.hadoop.InvertedIndex`
- `scripts/logs.sh`: tails container logs
- `scripts/down.sh`: stops stack
- `scripts/clean.sh`: removes stack, volumes, and Maven build outputs

## Maven Tests

Run tests from `examples/`:

```bash
mvn test
```

Test coverage includes:
- mapper behavior
- reducer behavior
- deterministic output formatting
- mini-cluster style smoke test for job execution

## Environment Variables

`.env.example`:

```env
HADOOP_VERSION=3.4.2
PROJECT_NAME=hadoop-tutorial
```

Copy to `.env` (done automatically by `scripts/setup.sh`) if missing.

## Troubleshooting

- If Hadoop container is not running, start with `scripts/setup.sh`.
- If output directory exists, run scripts already remove it before job execution.
- To reset everything: `scripts/clean.sh`.
