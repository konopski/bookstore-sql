#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")"

JAR="target/bookstore-0.0.1-SNAPSHOT.jar"

needs_build=0
if [[ ! -f "$JAR" ]]; then
    needs_build=1
elif [[ -n "$(find pom.xml src -newer "$JAR" -print -quit 2>/dev/null)" ]]; then
    needs_build=1
fi

if (( needs_build )); then
    echo ">> building..."
    ./mvnw -q -DskipTests package
fi

URL="http://localhost:8080/h2-console"
DATA_ABS="$(pwd)/data/bookstore"
JDBC="jdbc:h2:file:${DATA_ABS};MODE=MSSQLServer;SCHEMA=DBO"

echo ">> starting bookstore"
echo ">> H2 console: $URL"
echo ">> W konsoli wklej PONIZSZY JDBC URL (schema DBO domyslna, tabele od razu widoczne):"
echo ">>   $JDBC"
echo ">> user: sa   password: (empty)"

# Auto-open the H2 console in the browser once the server is up.
# Disable with: NO_BROWSER=1 ./run.sh
if [[ "${NO_BROWSER:-0}" != "1" ]] && command -v xdg-open >/dev/null 2>&1; then
    (
        for _ in $(seq 1 60); do
            if curl -sSf -o /dev/null "$URL" 2>/dev/null; then
                xdg-open "$URL" >/dev/null 2>&1
                exit 0
            fi
            sleep 1
        done
    ) &
fi

exec java -jar "$JAR" "$@"
