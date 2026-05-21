#!/bin/sh
set -e

if [ ! -f /seed/setup.sql ]; then
  echo "Missing /seed/setup.sql" >&2
  exit 1
fi

mysql --default-character-set=utf8mb4 -uroot -p"${MYSQL_ROOT_PASSWORD}" < /seed/setup.sql
