#!/bin/sh
set -e
cd "$(dirname "$0")"
git pull
docker compose up --build -d
