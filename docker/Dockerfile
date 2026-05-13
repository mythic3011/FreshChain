# syntax=docker/dockerfile:1.7

FROM maven:3.9.8-eclipse-temurin-21 AS builder
WORKDIR /build

COPY pom.xml ./

RUN --mount=type=cache,target=/root/.m2 \
    set -eux; \
    for i in 1 2 3 4 5; do \
      mvn -B dependency:go-offline -DskipTests \
        -Dmaven.wagon.http.retryHandler.count=5 \
        -Dmaven.wagon.httpconnectionManager.ttlSeconds=120 \
        -Dmaven.wagon.http.pool=false \
        && break; \
      if [ "$i" -eq 5 ]; then exit 1; fi; \
      echo "Maven dependency download failed (attempt $i). Retrying in 8s..."; \
      sleep 8; \
    done

COPY frontend ./frontend
COPY src ./src

RUN --mount=type=cache,target=/root/.m2 \
    set -eux; \
    for i in 1 2 3 4 5; do \
      mvn -B clean package -DskipTests \
        -Dmaven.wagon.http.retryHandler.count=5 \
        -Dmaven.wagon.httpconnectionManager.ttlSeconds=120 \
        -Dmaven.wagon.http.pool=false \
        && break; \
      if [ "$i" -eq 5 ]; then exit 1; fi; \
      echo "Maven build failed (attempt $i). Retrying in 8s..."; \
      sleep 8; \
    done

RUN set -eux; \
    mkdir -p /build/rootfs; \
    cd /build/rootfs; \
    jar -xf /build/target/*.war; \
    test -f /build/rootfs/WEB-INF/web.xml

FROM tomcat:10.1.54-jre21-temurin

ARG ERROR_UI_VENDOR_URL="https://cdnjs.cloudflare.com/ajax/libs/tailwindcss-browser/4.1.12/index.global.min.js"
ARG ERROR_UI_VENDOR_FILE="tailwindcss-browser-4.1.12.min.js"
ARG ERROR_UI_VENDOR_SHA256="838bb44cb1fd50f1db0e3aeb3238515153eda8a28b4fbb59fe1388602a1d7fbd"

RUN set -eux; \
    sed -i 's/Connector port="8080" protocol="HTTP\/1.1"/Connector port="8080" protocol="HTTP\/1.1" server="" xpoweredBy="false"/' /usr/local/tomcat/conf/server.xml; \
    if grep -q 'org.apache.catalina.valves.ErrorReportValve' /usr/local/tomcat/conf/server.xml; then \
      sed -i 's/<Valve className="org.apache.catalina.valves.ErrorReportValve"[^>]*\/>/<Valve className="org.apache.catalina.valves.ErrorReportValve" showReport="false" showServerInfo="false" \/>/' /usr/local/tomcat/conf/server.xml; \
    else \
      sed -i '/<\/Host>/i\        <Valve className="org.apache.catalina.valves.ErrorReportValve" showReport="false" showServerInfo="false" />' /usr/local/tomcat/conf/server.xml; \
    fi; \
    grep -q 'server="" xpoweredBy="false"' /usr/local/tomcat/conf/server.xml; \
    grep -q 'org.apache.catalina.valves.ErrorReportValve' /usr/local/tomcat/conf/server.xml; \
    grep -q 'showReport="false"' /usr/local/tomcat/conf/server.xml; \
    grep -q 'showServerInfo="false"' /usr/local/tomcat/conf/server.xml

COPY --from=builder /build/rootfs/ /usr/local/tomcat/webapps/ROOT/

RUN set -eux; \
    rm -rf /usr/local/tomcat/work/* /usr/local/tomcat/temp/*; \
    mkdir -p /usr/local/tomcat/webapps/ROOT/error/vendor; \
    curl -fsSL "${ERROR_UI_VENDOR_URL}" \
      -o "/usr/local/tomcat/webapps/ROOT/error/vendor/${ERROR_UI_VENDOR_FILE}"; \
    echo "${ERROR_UI_VENDOR_SHA256}  /usr/local/tomcat/webapps/ROOT/error/vendor/${ERROR_UI_VENDOR_FILE}" | sha256sum -c -; \
    cp "/usr/local/tomcat/webapps/ROOT/error/vendor/${ERROR_UI_VENDOR_FILE}" \
      /usr/local/tomcat/webapps/ROOT/error/vendor/tailwindcss-browser.min.js

COPY docker/docker-entrypoint.sh /usr/local/bin/docker-entrypoint.sh

RUN set -eux; \
    chmod +x /usr/local/bin/docker-entrypoint.sh

EXPOSE 8080
ENTRYPOINT ["/usr/local/bin/docker-entrypoint.sh"]
