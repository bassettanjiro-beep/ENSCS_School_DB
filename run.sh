#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
driver=${PGJDBC_JAR:-}
if [[ -z "$driver" ]]; then
    for candidate in lib/postgresql*.jar /usr/share/java/postgresql.jar /usr/share/ghidra/Ghidra/Features/BSim/lib/postgresql-*.jar; do
        if [[ -r "$candidate" ]]; then driver=$candidate; break; fi
    done
fi
if [[ ! -r "$driver" ]]; then
    echo "Set PGJDBC_JAR to a PostgreSQL JDBC driver jar (see README.md)." >&2
    exit 1
fi
mkdir -p build
javac -encoding UTF-8 --release 17 -d build gui/enscs/*.java gui/enscs/ui/*.java
if [[ ${1:-} == --test ]]; then
    javac -encoding UTF-8 --release 17 -cp build -d build tests/enscs/Integration.java
    exec java -cp "build:$driver" enscs.Integration
fi
exec java -cp "build:$driver" enscs.SchoolApp
