#!/bin/sh
set -e
# Replace DB host in web.xml at container start using env vars, then run Tomcat
if [ -f /usr/local/tomcat/webapps/ROOT/WEB-INF/web.xml ]; then
  sed -i "s|jdbc:mysql://localhost:3306/itp4511_db|jdbc:mysql://${DB_HOST:-db}:${DB_PORT:-3306}/${DB_NAME:-itp4511_db}|g" /usr/local/tomcat/webapps/ROOT/WEB-INF/web.xml || true
fi
exec catalina.sh run
