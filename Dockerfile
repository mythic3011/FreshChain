FROM maven:3.8.8-eclipse-temurin-17 AS builder
WORKDIR /build
COPY pom.xml ./
COPY src ./src
RUN mvn clean package -DskipTests

FROM tomcat:9.0-jdk17
RUN apt-get update && apt-get install -y unzip && rm -rf /var/lib/apt/lists/*
COPY --from=builder /build/target/*.war /tmp/app.war
RUN mkdir -p /usr/local/tomcat/webapps/ROOT \
    && unzip /tmp/app.war -d /usr/local/tomcat/webapps/ROOT \
    && rm /tmp/app.war
COPY docker-entrypoint.sh /usr/local/bin/docker-entrypoint.sh
RUN chmod +x /usr/local/bin/docker-entrypoint.sh
EXPOSE 8080
ENTRYPOINT ["/usr/local/bin/docker-entrypoint.sh"]
