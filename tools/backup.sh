#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."

STAMP="$(date +%Y%m%d-%H%M%S)"
DEST="${BACKUP_DIR:-server/backups}"
mkdir -p "${DEST}"
ARCHIVE="${DEST}/arda-${STAMP}.tar.gz"

echo "Backing up world, configs and server files to ${ARCHIVE}..."
tar -czf "${ARCHIVE}" \
    -C server world config server.properties eula.txt start.sh MAP_CREDITS.txt user_jvm_args.txt
printf 'Backup complete: %s\n' "${ARCHIVE}"
