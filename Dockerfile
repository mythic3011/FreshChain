FROM maven:3.9.8-eclipse-temurin-21 AS builder
WORKDIR /build
COPY pom.xml ./
COPY frontend ./frontend
COPY src ./src
RUN mvn clean package -DskipTests

FROM tomcat:10.1.24-jre21-temurin
RUN apt-get update && apt-get install -y unzip && rm -rf /var/lib/apt/lists/*
COPY --from=builder /build/target/*.war /tmp/app.war
RUN mkdir -p /usr/local/tomcat/webapps/ROOT \
    && unzip /tmp/app.war -d /usr/local/tomcat/webapps/ROOT \
    && rm /tmp/app.war
COPY docker-entrypoint.sh /usr/local/bin/docker-entrypoint.sh
RUN chmod +x /usr/local/bin/docker-entrypoint.sh
EXPOSE 8080
ENTRYPOINT ["/usr/local/bin/docker-entrypoint.sh"]
