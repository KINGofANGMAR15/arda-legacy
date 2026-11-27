#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
if [[ ! -f run.sh ]]; then
    echo "Forge server is not installed yet. Run tools/setup_server.sh first." >&2
    exit 1
fi
if [[ ! -f eula.txt ]] || ! grep -q '^eula=true' eula.txt; then
    echo "Set eula=true in server/eula.txt after reading https://aka.ms/MinecraftEULA" >&2
    exit 1
fi

# Forge 1.20.1 runs on Java 17. Prefer an explicit Java 17 home,
# then the per-user JDK installed for this project, then PATH.
JAVA_MAJOR="$(java -version 2>&1 | sed -n 's/.*version "\([0-9][0-9]*\).*/\1/p' | head -n 1)"
if [[ "$JAVA_MAJOR" != "17" ]]; then
    for candidate in "${JAVA_HOME:-}" "$HOME/.jdks/temurin-17" \
                     "$HOME/.gradle/jdks/eclipse_adoptium-17-amd64-linux.2"; do
        if [[ -n "$candidate" && -x "$candidate/bin/java" ]]; then
            export JAVA_HOME="$candidate"
            export PATH="$JAVA_HOME/bin:$PATH"
            JAVA_MAJOR="$(java -version 2>&1 | sed -n 's/.*version "\([0-9][0-9]*\).*/\1/p' | head -n 1)"
            if [[ "$JAVA_MAJOR" == "17" ]]; then
                break
            fi
        fi
    done
fi
if [[ "$JAVA_MAJOR" != "17" ]]; then
    echo "Arda Legacy requires Java 17 (found ${JAVA_MAJOR:-unknown})." >&2
    echo "Set JAVA_HOME to a Java 17 JDK or put its bin directory first in PATH." >&2
    exit 1
fi

exec ./run.sh "$@"
