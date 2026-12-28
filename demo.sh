#!/usr/bin/env bash
# Local, disposable teaching cluster. No changes to an installed PostgreSQL service.
set -euo pipefail
cd "$(dirname "$0")"
umask 077
if command -v pg_config >/dev/null; then PATH="$(pg_config --bindir):$PATH"; fi
if ! command -v initdb >/dev/null; then
    for bin in /usr/lib/postgresql/*/bin; do
        if [[ -x "$bin/initdb" ]]; then PATH="$bin:$PATH"; fi
    done
fi
for tool in initdb pg_ctl psql createdb java javac; do
    command -v "$tool" >/dev/null || { echo "Missing $tool. See README.md." >&2; exit 1; }
done
port=${SCHOOL_PORT:-55432}
[[ "$port" =~ ^[0-9]{4,5}$ ]] && (( port >= 1024 && port <= 65535 )) || { echo 'Choose a port from 1024 to 65535.' >&2; exit 1; }
tmp=$(mktemp -d /tmp/enscs-demo.XXXXXXXX)
cleanup() {
    if [[ -f "$tmp/data/postmaster.pid" ]]; then
        pg_ctl -D "$tmp/data" -m fast -w stop || return
    fi
    rm -rf -- "$tmp"
}
trap cleanup EXIT
initdb -D "$tmp/data" -U school_owner --auth-local=peer --auth-host=scram-sha-256 --encoding=UTF8 --locale=C >/dev/null
# The socket is inside a private 0700 directory accessible only to this OS user.
printf 'local all all trust\nhost school_db +enscs_admin,+enscs_teacher,+enscs_student 127.0.0.1/32 scram-sha-256\n' > "$tmp/data/pg_hba.conf"
pg_ctl -D "$tmp/data" -o "-h 127.0.0.1 -k $tmp -p $port" -l "$tmp/server.log" -w start || { cat "$tmp/server.log"; exit 1; }
export PGHOST="$tmp" PGPORT="$port" PGUSER=school_owner PGDATABASE=school_db
createdb school_db
psql -X -q -v ON_ERROR_STOP=1 -f schema.sql -f seed.sql -f security_roles.sql -f tests/check.sql
export SCHOOL_DB_URL="jdbc:postgresql://127.0.0.1:$port/school_db"
echo "Temporary database ready. All demo edits are discarded on exit."
./run.sh "$@"
