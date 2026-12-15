#!/bin/sh
# Points Package.swift at the XCFramework zip of a release.
# Usage: scripts/update-package-swift.sh <version> <checksum>
set -eu

cd "$(dirname "$0")/.."
VERSION="$1"
CHECKSUM="$2"

case "$CHECKSUM" in
  *[!0-9a-f]* | "") echo "checksum must be lowercase hex" >&2; exit 1 ;;
esac

URL="https://github.com/vinodkumarnalla/kmplogger/releases/download/v$VERSION/KMPLoggerKit.xcframework.zip"
sed -i '' \
  -e "s|url: \"[^\"]*\"|url: \"$URL\"|" \
  -e "s|checksum: \"[^\"]*\"|checksum: \"$CHECKSUM\"|" \
  Package.swift
grep -n -E "url:|checksum:" Package.swift
