#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
VERSION="${1:-0.1.0}"
OUTPUT="${TMPDIR:-/tmp}/pinkos-$VERSION-source.tar.gz"
tar -czf "$OUTPUT" --exclude='*/target' --exclude='*/target/*' --exclude='website/.vitepress/cache' --exclude='website/.vitepress/dist' --exclude='pinkos-*-source.tar.gz' --exclude='.git' --exclude='.idea' -C "$ROOT" .
printf 'Created %s\n' "$OUTPUT"
