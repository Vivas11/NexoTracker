# syntax=docker/dockerfile:1

# ---------- Build ----------
FROM eclipse-temurin:25-jdk-noble AS build
WORKDIR /workspace

# Dependencies first: this layer is cached until pom.xml changes.
COPY mvnw pom.xml ./
COPY .mvn .mvn
RUN chmod +x mvnw && ./mvnw -B -q dependency:go-offline

COPY src src
# Tests run in CI; the image build only packages the application.
RUN ./mvnw -B -q package -DskipTests \
    && java -Djarmode=tools -jar target/app.jar extract --layers --launcher --destination target/extracted

# ---------- Runtime ----------
FROM eclipse-temurin:25-jre-noble
WORKDIR /app

RUN useradd --system --uid 10001 --create-home spring
USER spring

# Spring Boot layers, from least to most frequently changed, for small image updates.
COPY --from=build /workspace/target/extracted/dependencies/ ./
COPY --from=build /workspace/target/extracted/spring-boot-loader/ ./
COPY --from=build /workspace/target/extracted/snapshot-dependencies/ ./
COPY --from=build /workspace/target/extracted/application/ ./

ENV SPRING_PROFILES_ACTIVE=prod \
    JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75 -XX:+ExitOnOutOfMemoryError"

EXPOSE 8081

# Readiness probe without extra packages (bash /dev/tcp), used by Docker and Compose.
HEALTHCHECK --interval=10s --timeout=3s --start-period=40s --retries=5 \
    CMD bash -c 'exec 3<>/dev/tcp/127.0.0.1/8081 && printf "GET /actuator/health/readiness HTTP/1.0\r\nHost: localhost\r\n\r\n" >&3 && grep -q "\"UP\"" <&3'

ENTRYPOINT ["java", "org.springframework.boot.loader.launch.JarLauncher"]
