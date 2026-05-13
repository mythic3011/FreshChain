#!/bin/sh
set -e

HOST=${DB_HOST:-db}
PORT=${DB_PORT:-3306}
USER=${DB_USER:-root}
PASS=${DB_PASSWORD:-}
export MYSQL_PWD="${PASS}"

echo "Waiting for MySQL at ${HOST}:${PORT}..."
until mysql -h"${HOST}" -P"${PORT}" -u"${USER}" -e 'select 1' >/dev/null 2>&1; do
  sleep 1
done

echo "MySQL is up - applying SQL files from /files"
for f in /files/*.sql; do
  if [ -f "$f" ]; then
    echo "Applying $f"
    mysql -h"${HOST}" -P"${PORT}" -u"${USER}" < "$f"
  fi
done

echo "Bootstrap complete"
