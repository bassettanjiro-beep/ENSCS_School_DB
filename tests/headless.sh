#!/usr/bin/env bash
# Isolated PostgreSQL and Swing checks without a server socket or desktop.
set -euo pipefail
cd "$(dirname "$0")/.."
if command -v pg_config >/dev/null; then PATH="$(pg_config --bindir):$PATH"; fi
umask 077
tmp=$(mktemp -d /tmp/enscs-check.XXXXXXXX)
trap 'rm -rf -- "$tmp"' EXIT
initdb -D "$tmp/pg" -U installer --auth-local=peer --auth-host=scram-sha-256 --locale=C --encoding=UTF8 >/dev/null
mkdir -p build docs
javac -encoding UTF-8 --release 17 -d build gui/enscs/*.java gui/enscs/ui/*.java tests/enscs/*.java
java -cp build enscs.Verify export "$tmp" > "$tmp/export.sql"
cat tests/transactions.sql >> "$tmp/export.sql"
for f in schema.sql seed.sql security_roles.sql tests/check.sql queries.sql "$tmp/export.sql"; do
    postgres --single -D "$tmp/pg" -j postgres < "$f" > "$tmp/output" 2>&1 || { cat "$tmp/output"; exit 1; }
    if grep -E 'ERROR:|FATAL:|PANIC:' "$tmp/output"; then echo "Failed in $f"; exit 1; fi
    echo "Passed $f"
    if [[ "$f" == "$tmp/export.sql" ]]; then
        grep -q 'updated_grade = "19"' "$tmp/output" || { echo "Grade edit failed"; exit 1; }
    fi
done
java -Djava.awt.headless=true -cp build enscs.Responsiveness
java -Djava.awt.headless=true -cp build enscs.Verify render "$tmp"
