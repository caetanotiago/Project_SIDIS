# syntax=docker/dockerfile:1.7
# Maintenance service image (SIDIS Assignment 3, WP5). Build from the code/ folder (the service needs the common module):
#   docker build -f maintenance/Dockerfile -t aisafe/maintenance:dev .

FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /src
COPY pom.xml mvnw ./
COPY .mvn .mvn
COPY common/pom.xml common/pom.xml
COPY maintenance/pom.xml maintenance/pom.xml
COPY aircraftmanagement/pom.xml aircraftmanagement/pom.xml
COPY airports/pom.xml airports/pom.xml
COPY flightroutes/pom.xml flightroutes/pom.xml
COPY common/src common/src
COPY maintenance/src maintenance/src
RUN --mount=type=cache,target=/root/.m2 mvn -B -q -pl common,maintenance -am package -DskipTests \
    && cp maintenance/target/maintenance-*.jar /src/app.jar

FROM eclipse-temurin:21-jre-jammy
RUN groupadd --system --gid 10001 aisafe && useradd --system --uid 10001 --gid aisafe --home /app aisafe \
    && mkdir -p /app/logs /data && chown -R aisafe:aisafe /app /data
WORKDIR /app
COPY --from=build --chown=aisafe:aisafe /src/app.jar /app/app.jar
USER 10001:10001
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75 -XX:+ExitOnOutOfMemoryError" \
    SPRING_DATASOURCE_URL="jdbc:h2:file:/data/maintenancedb" \
    SPRING_H2_CONSOLE_ENABLED="false"
EXPOSE 8082
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]
