#!/bin/sh
set -eu

python -m uvicorn inference.app:app --host 127.0.0.1 --port 8001 &
model_pid=$!

java -jar /app/railsense.jar --server.port="${PORT:-80}" &
api_pid=$!

shutdown() {
  kill "$api_pid" "$model_pid" 2>/dev/null || true
  wait "$api_pid" "$model_pid" 2>/dev/null || true
}
trap shutdown EXIT INT TERM

wait "$api_pid"
