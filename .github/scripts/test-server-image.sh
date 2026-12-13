#!/usr/bin/env bash
# Exercise the production image twice, with the same disposable database.
set -euo pipefail

work=$(mktemp -d)
image="gizmo-review:${work##*/}"
container=''
cleanup() {
  if [[ -n "$container" ]]; then
    docker rm -f "$container" >/dev/null 2>&1 || true
  fi
  docker image rm "$image" >/dev/null 2>&1 || true
  rm -rf -- "$work"
}
trap cleanup EXIT

mkdir -p "$work/context/server/build/install" "$work/data"
cp Dockerfile "$work/context/"
cp -R server/build/install/server-shadow "$work/context/server/build/install/"
docker build -t "$image" "$work/context"
for startup in 1 2; do
  container=$(docker run -d --user "$(id -u):$(id -g)" --network none \
    --mount "type=bind,src=$work/data,dst=/app/data" \
    -e SECRET_JWT=ci-only-non-production-test-key-0123456789 "$image")
  for attempt in {1..30}; do
    if docker exec "$container" wget -qO- http://127.0.0.1:8080/ | grep -q 'Hello World!'; then break; fi
    sleep 1
  done
  docker exec "$container" wget -qO- http://127.0.0.1:8080/ | grep -q 'Hello World!'
  docker stop "$container"
  docker rm "$container"
  container=''
  python3 .github/scripts/check-database.py "$work/data/gizmopoker.db" "$startup"
done
