#!/usr/bin/env bash
set -euo pipefail

ssh -N aliyun2738 \
  -o ServerAliveInterval=30 \
  -o ServerAliveCountMax=3 \
  -o TCPKeepAlive=yes \
  -o ExitOnForwardFailure=yes \
  -L 13306:127.0.0.1:3306 \
  -L 16380:127.0.0.1:6379 \
  -L 1884:127.0.0.1:1883 \
  -L 18084:127.0.0.1:18083 \
  -L 6031:127.0.0.1:6030 \
  -L 9001:127.0.0.1:9000 \
  -L 9002:127.0.0.1:9001 \
  -L 9091:127.0.0.1:9090 \
  -L 3001:127.0.0.1:3000 \
  -L 3101:127.0.0.1:3100
