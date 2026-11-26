#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."

MAP_ZIP="${MAP_ZIP:-/tmp/opencode/lotr-map/Full-Middle-Earth.zip}"
MAP_SHA256="${MAP_SHA256:-91be3f20dea9aefe49762cfada4ab1d83c9676fe4c28b6bd63ddb338c90808b1}"
TARGET="server/world"

if [[ ! -f "${MAP_ZIP}" ]]; then
    echo "Map archive not found: ${MAP_ZIP}" >&2
    echo "Download it from https://www.curseforge.com/minecraft/worlds/modded-middle-earth/files/5987609" >&2
    echo "and set MAP_ZIP=/path/to/Middle\\ Earth.zip" >&2
    exit 1
fi

if [[ -n "${MAP_SHA256}" ]]; then
    echo "Verifying map archive..."
    ACTUAL_SHA256="$(sha256sum "${MAP_ZIP}" | cut -d' ' -f1)"
    if [[ "${ACTUAL_SHA256}" != "${MAP_SHA256}" ]]; then
        echo "SHA-256 mismatch for ${MAP_ZIP}" >&2
        echo "expected: ${MAP_SHA256}" >&2
        echo "actual:   ${ACTUAL_SHA256}" >&2
        echo "Set MAP_SHA256= to skip verification for a different map archive." >&2
        exit 1
    fi
fi

if [[ -d "${TARGET}" ]]; then
    BACKUP="server/backups/world-before-map-$(date +%Y%m%d-%H%M%S).tar.gz"
    mkdir -p server/backups
    echo "Backing up existing world to ${BACKUP}..."
    tar -czf "${BACKUP}" -C server world
    rm -rf "${TARGET}"
fi

TMP="server/.map-extract"
rm -rf "${TMP}"
mkdir -p "${TMP}"
echo "Extracting ${MAP_ZIP}..."
unzip -q "${MAP_ZIP}" -d "${TMP}"
if [[ ! -d "${TMP}/Middle Earth" ]]; then
    echo "Unexpected archive layout: expected 'Middle Earth/'" >&2
    rm -rf "${TMP}"
    exit 1
fi
mv "${TMP}/Middle Earth" "${TARGET}"
rm -rf "${TMP}"

printf 'Map installed to %s (source: %s).\n' "${TARGET}" "${MAP_ZIP}"
printf 'On first server start Minecraft will upgrade the world from 1.19.2 to 1.20.1.\n'
printf 'Make a backup before the first start if you care about the original archive.\n'
