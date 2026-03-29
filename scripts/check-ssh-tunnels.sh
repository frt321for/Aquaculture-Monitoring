#!/usr/bin/env bash
set -euo pipefail

ports=(13306 16380 1884 18084 6031 9001 9002 9091 3001 3101)

for port in "${ports[@]}"; do
  if timeout 1 bash -c "</dev/tcp/127.0.0.1/${port}" 2>/dev/null; then
    echo "[OK] 127.0.0.1:${port}"
  else
    echo "[FAIL] 127.0.0.1:${port}"
  fi
done
