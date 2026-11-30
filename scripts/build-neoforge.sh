#!/usr/bin/env bash
set -euo pipefail

# Build script for Terra 7.0.0 (NeoForge 1.21.11)
# Usage: ./scripts/build-neoforge.sh [--clean] [--with-fabric] [extra gradle args...]

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
REQUIRED_JAVA=21

TASKS=(":platforms:neoforge:build")
EXTRA_ARGS=()

while [[ $# -gt 0 ]]; do
    case "$1" in
        --clean)
            TASKS=("clean" "${TASKS[@]}")
            shift
            ;;
        --with-fabric)
            TASKS+=(":platforms:fabric:build")
            shift
            ;;
        -h|--help)
            echo "Usage: $0 [--clean] [--with-fabric] [extra gradle args...]"
            echo "Builds Terra for Terra 7.0.0 (NeoForge 1.21.11) (requires JDK ${REQUIRED_JAVA}+)."
            exit 0
            ;;
        *)
            EXTRA_ARGS+=("$1")
            shift
            ;;
    esac
done

JAVA_BIN="${JAVA_HOME:+$JAVA_HOME/bin/}java"
if ! command -v "$JAVA_BIN" >/dev/null 2>&1; then
    echo "Error: Java not found. Please install JDK ${REQUIRED_JAVA} and set JAVA_HOME." >&2
    exit 1
fi

JAVA_VER="$("$JAVA_BIN" -version 2>&1 | awk -F '[".]' '/version/ {print ($2 == "1" ? $3 : $2); exit}')"
if [[ -n "$JAVA_VER" && "$JAVA_VER" -lt "$REQUIRED_JAVA" ]]; then
    echo "Error: JDK ${REQUIRED_JAVA}+ is required for Terra 7.0.0 (NeoForge 1.21.11), but found Java ${JAVA_VER}." >&2
    exit 1
fi

cd "$REPO_ROOT"
echo "Building Terra 7.0.0 (NeoForge 1.21.11) with Java ${JAVA_VER:-unknown}..."
./gradlew "${TASKS[@]}" "${EXTRA_ARGS[@]}"

JAR=""
for c in "$REPO_ROOT"/platforms/neoforge/build/libs/Terra-neoforge-*.jar; do
    [[ -f "$c" ]] || continue
    case "$c" in
        *-shaded.jar|*-sources.jar|*-dev.jar|*-dev-shadow.jar) continue ;;
        *) JAR="$c"; break ;;
    esac
done

echo ""
if [[ -n "$JAR" ]]; then
    echo "Build complete: $JAR"
else
    echo "Build complete. Output JARs are in: $REPO_ROOT/platforms/neoforge/build/libs/"
fi
