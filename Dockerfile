# Build stage: compile and package the Spring Boot jar with the Maven Wrapper on JDK 25.
FROM eclipse-temurin:25-jdk AS build
WORKDIR /app
COPY .mvn .mvn
COPY mvnw pom.xml ./
# mvnw may have Windows line endings after a checkout on Windows; normalise it.
RUN sed -i 's/\r$//' mvnw && chmod +x mvnw && ./mvnw -B -q dependency:go-offline
COPY src src
# Tests already run in CI (mvn -B verify); the image build only packages the app.
RUN ./mvnw -B -q package -DskipTests

# Run stage: only the JRE and the jar.
FROM eclipse-temurin:25-jre
# Version of the image, set by CI (pom version + short commit SHA); "dev" for local builds.
ARG APP_VERSION=dev
LABEL org.opencontainers.image.title="study-room-reservation" \
      org.opencontainers.image.version="${APP_VERSION}"
WORKDIR /app
RUN useradd --system --no-create-home app
COPY --from=build /app/target/*.jar app.jar
USER app
EXPOSE 8080
# Health check without extra packages (the JRE image has no curl): bash opens a TCP
# connection to the app and checks that /actuator/health answers "status":"UP".
HEALTHCHECK --interval=10s --timeout=3s --start-period=30s --retries=3 \
  CMD bash -c 'exec 3<>/dev/tcp/127.0.0.1/8080 && printf "GET /actuator/health HTTP/1.0\r\nHost: localhost\r\n\r\n" >&3 && grep -q "\"status\":\"UP\"" <&3'
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
