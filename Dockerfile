# syntax=docker/dockerfile:1

# ---- Build stage: compile and package the jar ----
FROM eclipse-temurin:27-jdk AS build
WORKDIR /app

# Copy the build definition first so dependency downloads are cached
# until pom.xml changes.
COPY mvnw pom.xml ./
COPY .mvn .mvn
RUN chmod +x mvnw && ./mvnw --batch-mode --no-transfer-progress dependency:go-offline

COPY config config
COPY src src
# Tests run in CI (they need Docker for Testcontainers), so skip them here.
RUN ./mvnw --batch-mode --no-transfer-progress package -DskipTests \
    && cp target/*.jar app.jar

# ---- Runtime stage: JRE only, non-root user ----
FROM eclipse-temurin:27-jre
WORKDIR /app

RUN groupadd --system app && useradd --system --gid app app
COPY --from=build /app/app.jar app.jar
USER app

EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "/app/app.jar"]
