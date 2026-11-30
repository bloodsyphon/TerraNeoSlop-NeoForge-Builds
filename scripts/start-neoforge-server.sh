#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"

SERVER_DIR="${SERVER_DIR:-./neoforge-server}"
NEOFORGE_VERSION="${NEOFORGE_VERSION:-26.3.0.118}"
TERRA_PRESET="${TERRA_PRESET:-terra:origen/origen}"
MEMORY="${MEMORY:-4G}"
TERRA_JAR="${TERRA_JAR:-}"
ACCEPT_EULA=false
SETUP_ONLY=false

usage() {
    cat <<EOF
Usage: $(basename "$0") [options]

Sets up and starts a Minecraft 26.2 NeoForge dedicated server configured
to generate its world with Terra and the bundled Origen pack.

Options:
  --dir <path>         Server directory (default: ./neoforge-server)
  --jar <path>         Path to Terra-neoforge-*.jar (default: auto-detected from build/libs)
  --neoforge <ver>     NeoForge version to install (default: 26.2.0.95)
  --preset <id>        Terra world preset level-type (default: terra:origen/origen)
  --memory <size>      JVM heap size for -Xms/-Xmx (default: 4G)
  --accept-eula        Accept the Minecraft EULA (https://aka.ms/MinecraftEULA)
  --setup-only         Install and configure the server without starting it
  -h, --help           Show this help message
EOF
}

while [[ $# -gt 0 ]]; do
    case "$1" in
        --dir)         SERVER_DIR="$2"; shift 2 ;;
        --jar)         TERRA_JAR="$2"; shift 2 ;;
        --neoforge)    NEOFORGE_VERSION="$2"; shift 2 ;;
        --preset)      TERRA_PRESET="$2"; shift 2 ;;
        --memory)      MEMORY="$2"; shift 2 ;;
        --accept-eula) ACCEPT_EULA=true; shift ;;
        --setup-only)  SETUP_ONLY=true; shift ;;
        -h|--help)     usage; exit 0 ;;
        *)             echo "Unknown option: $1" >&2; usage; exit 1 ;;
    esac
done

# Resolve Java 25+
if [[ -n "${JAVA_HOME:-}" && -x "$JAVA_HOME/bin/java" ]]; then
    JAVA_BIN="$JAVA_HOME/bin/java"
elif command -v java >/dev/null 2>&1; then
    JAVA_BIN="$(command -v java)"
else
    echo "Error: Java 25+ is required but was not found in PATH or JAVA_HOME." >&2
    exit 1
fi

# Auto-detect built Terra NeoForge JAR if not provided
if [[ -z "$TERRA_JAR" ]]; then
    shopt -s nullglob
    candidates=("$REPO_ROOT"/platforms/neoforge/build/libs/Terra-neoforge-*.jar)
    shopt -u nullglob
    for c in "${candidates[@]}"; do
        case "$c" in
            *-shaded.jar|*-sources.jar|*-dev.jar|*-dev-shadow.jar) continue ;;
            *) TERRA_JAR="$c"; break ;;
        esac
    done
fi

if [[ -z "$TERRA_JAR" || ! -f "$TERRA_JAR" ]]; then
    echo "Error: Could not find Terra NeoForge JAR." >&2
    echo "Build it first with: ./gradlew :platforms:neoforge:build" >&2
    echo "Or pass it explicitly with: --jar /path/to/Terra-neoforge-*.jar" >&2
    exit 1
fi

TERRA_JAR="$(cd "$(dirname "$TERRA_JAR")" && pwd)/$(basename "$TERRA_JAR")"
mkdir -p "$SERVER_DIR"
SERVER_DIR="$(cd "$SERVER_DIR" && pwd)"

# 1. Install NeoForge server if not already installed
if [[ ! -f "$SERVER_DIR/run.sh" ]]; then
    INSTALLER_NAME="neoforge-${NEOFORGE_VERSION}-installer.jar"
    INSTALLER_URL="https://maven.neoforged.net/releases/net/neoforged/neoforge/${NEOFORGE_VERSION}/${INSTALLER_NAME}"
    INSTALLER_PATH="$SERVER_DIR/$INSTALLER_NAME"

    echo "Downloading NeoForge ${NEOFORGE_VERSION} installer..."
    if command -v curl >/dev/null 2>&1; then
        curl -fsSL "$INSTALLER_URL" -o "$INSTALLER_PATH"
    elif command -v wget >/dev/null 2>&1; then
        wget -qO "$INSTALLER_PATH" "$INSTALLER_URL"
    else
        echo "Error: curl or wget is required to download the NeoForge installer." >&2
        exit 1
    fi

    echo "Installing NeoForge ${NEOFORGE_VERSION} server into $SERVER_DIR..."
    (cd "$SERVER_DIR" && "$JAVA_BIN" -jar "$INSTALLER_PATH" --installServer)
    rm -f "$INSTALLER_PATH" "$SERVER_DIR/${INSTALLER_NAME}.log"
fi

# 2. Install Terra NeoForge JAR into mods/
mkdir -p "$SERVER_DIR/mods"
rm -f "$SERVER_DIR"/mods/Terra-neoforge-*.jar
cp "$TERRA_JAR" "$SERVER_DIR/mods/"
echo "Installed mod: $(basename "$TERRA_JAR")"

# 3. Configure server.properties with Terra + Origen world preset
ESCAPED_PRESET="${TERRA_PRESET//:/\\:}"
PROPS_FILE="$SERVER_DIR/server.properties"
if [[ -f "$PROPS_FILE" ]]; then
    if grep -q '^level-type=' "$PROPS_FILE"; then
        sed -i "s|^level-type=.*|level-type=${ESCAPED_PRESET}|" "$PROPS_FILE"
    else
        printf '\nlevel-type=%s\n' "$ESCAPED_PRESET" >> "$PROPS_FILE"
    fi
else
    cat > "$PROPS_FILE" <<EOF
# Minecraft server properties
level-name=world
level-type=${ESCAPED_PRESET}
online-mode=true
EOF
fi
echo "Configured level-type=${TERRA_PRESET} in $PROPS_FILE"

# 4. Configure JVM memory args if not already set
JVM_ARGS_FILE="$SERVER_DIR/user_jvm_args.txt"
if [[ -f "$JVM_ARGS_FILE" ]] && ! grep -q '^-Xmx' "$JVM_ARGS_FILE"; then
    printf '\n-Xms%s\n-Xmx%s\n' "$MEMORY" "$MEMORY" >> "$JVM_ARGS_FILE"
fi

# 5. Handle EULA
EULA_FILE="$SERVER_DIR/eula.txt"
if [[ "$ACCEPT_EULA" == true ]]; then
    echo "eula=true" > "$EULA_FILE"
elif [[ ! -f "$EULA_FILE" ]] || ! grep -qi '^eula=true' "$EULA_FILE"; then
    cat <<EOF

Before starting the server, you must accept the Minecraft EULA:
  https://aka.ms/MinecraftEULA

Re-run this script with --accept-eula, or set 'eula=true' in:
  $EULA_FILE
EOF
    if [[ "$SETUP_ONLY" == false ]]; then
        exit 1
    fi
fi

if [[ "$SETUP_ONLY" == true ]]; then
    echo "Server setup complete in $SERVER_DIR."
    exit 0
fi

echo "Starting NeoForge server with Terra preset '${TERRA_PRESET}'..."
cd "$SERVER_DIR"
export PATH="$(dirname "$JAVA_BIN"):$PATH"
exec ./run.sh nogui
