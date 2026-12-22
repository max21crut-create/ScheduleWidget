#!/bin/sh
# Minimal Gradle wrapper bootstrap. GitHub runner downloads Gradle 8.9.
set -eu
WRAPPER_DIR="$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)"
DIST="$HOME/.gradle/wrapper/dists/gradle-8.9-bin/manual"
GRADLE="$DIST/gradle-8.9/bin/gradle"
if [ ! -x "$GRADLE" ]; then
  mkdir -p "$DIST"
  ARCHIVE="$DIST/gradle-8.9-bin.zip"
  if command -v curl >/dev/null 2>&1; then
    curl -fsSL https://services.gradle.org/distributions/gradle-8.9-bin.zip -o "$ARCHIVE"
  else
    wget -q https://services.gradle.org/distributions/gradle-8.9-bin.zip -O "$ARCHIVE"
  fi
  unzip -q -o "$ARCHIVE" -d "$DIST"
fi
exec "$GRADLE" "$@"
