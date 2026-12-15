#!/bin/sh
# Builds the release XCFramework, zips it for Swift Package Manager and prints its checksum.
# Usage: scripts/build-xcframework.sh [gradle command, default ./gradlew]
# Output: build/spm/KMPLoggerKit.xcframework.zip
set -eu

cd "$(dirname "$0")/.."
GRADLE="${1:-./gradlew}"

"$GRADLE" :kmplogger:assembleKMPLoggerKitReleaseXCFramework

rm -rf build/spm
mkdir -p build/spm
# ditto keeps the framework's symlinks and permissions intact.
ditto -c -k --sequesterRsrc --keepParent \
  kmplogger/build/XCFrameworks/release/KMPLoggerKit.xcframework \
  build/spm/KMPLoggerKit.xcframework.zip

swift package compute-checksum build/spm/KMPLoggerKit.xcframework.zip
