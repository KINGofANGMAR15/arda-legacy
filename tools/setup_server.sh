#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."

FORGE_VERSION="${FORGE_VERSION:-1.20.1-47.3.19}"
FORGE_INSTALLER="forge-${FORGE_VERSION}-installer.jar"
FORGE_URL="https://maven.minecraftforge.net/net/minecraftforge/forge/${FORGE_VERSION}/${FORGE_INSTALLER}"
MEMORY="${MEMORY:-4G}"
LEGENDARIUM_JAR="${LEGENDARIUM_JAR:-$HOME/Загрузки/1.20.X-Legendary-Item-v23.12.29.jar}"
CURIOS_JAR="${CURIOS_JAR:-$HOME/Загрузки/curios-forge-5.14.1-1.20.1.jar}"

mkdir -p server/mods server/config server/libraries

if [[ ! -f "server/${FORGE_INSTALLER}" && ! -f server/run.sh ]]; then
    echo "Downloading Forge ${FORGE_VERSION}..."
    curl -fL --retry 3 -o "server/${FORGE_INSTALLER}" "${FORGE_URL}"
fi
if [[ -f "server/${FORGE_INSTALLER}" && ! -f server/run.sh ]]; then
    echo "Installing Forge server (this can take a few minutes)..."
    (cd server && java -jar "${FORGE_INSTALLER}" --installServer)
fi

if [[ ! -f server/user_jvm_args.txt ]] || ! grep -q -- '-XX:+UseG1GC' server/user_jvm_args.txt; then
    if [[ -f server/user_jvm_args.txt ]]; then
        cp -n server/user_jvm_args.txt server/user_jvm_args.txt.default
    fi
    cat > server/user_jvm_args.txt <<JVM
# Arda Legacy JVM flags
-Xms2G
-Xmx${MEMORY}
-XX:+UseG1GC
-XX:+ParallelRefProcEnabled
-XX:MaxGCPauseMillis=200
-XX:+UnlockExperimentalVMOptions
-XX:+DisableExplicitGC
-XX:+AlwaysPreTouch
-XX:G1NewSizePercent=30
-XX:G1MaxNewSizePercent=40
-XX:G1HeapRegionSize=8M
-XX:G1ReservePercent=20
-XX:G1HeapWastePercent=5
-XX:G1MixedGCCountTarget=4
-XX:InitiatingHeapOccupancyPercent=15
-XX:G1MixedGCLiveThresholdPercent=90
-XX:G1RSetUpdatingPauseTimePercent=5
-XX:SurvivorRatio=32
-XX:+PerfDisableSharedMem
-XX:MaxTenuringThreshold=1
-Dusing.aikars.flags=https://mcflags.emc.gs
-Daikars.new.flags=true
JVM
fi

if [[ ! -d server/world ]]; then
    echo "Installing the Middle-earth world..."
    bash tools/install_map.sh || {
        echo "WARNING: map was not installed; put a world into server/world manually." >&2
    }
fi

echo "Building Arda Legacy..."
./gradlew build --no-daemon
MOD_VERSION="$(sed -n 's/^mod_version=//p' gradle.properties | head -1)"
if [[ -z "${MOD_VERSION}" || ! -f "build/libs/ardalegacy-${MOD_VERSION}.jar" ]]; then
    echo "Arda Legacy jar was not produced: build/libs/ardalegacy-${MOD_VERSION}.jar" >&2
    exit 1
fi
rm -f server/mods/ardalegacy-*.jar
cp -f "build/libs/ardalegacy-${MOD_VERSION}.jar" server/mods/

if [[ ! -f "${CURIOS_JAR}" ]]; then
    echo "ERROR: Curios API jar not found at ${CURIOS_JAR}" >&2
    echo "       Curios is required. Put curios-forge-5.14.1-1.20.1.jar into server/mods/." >&2
    exit 1
fi
cp -f "${CURIOS_JAR}" server/mods/

if [[ -f "${LEGENDARIUM_JAR}" ]]; then
    cp -f "${LEGENDARIUM_JAR}" server/mods/
else
    echo "WARNING: Legendarium jar not found at ${LEGENDARIUM_JAR}" >&2
    echo "         Put 1.20.X-Legendary-Item-v23.12.29.jar into server/mods/ manually." >&2
fi

chmod +x server/start.sh
printf '\nForge and Arda Legacy are ready. Start with: cd server && ./start.sh\n'
