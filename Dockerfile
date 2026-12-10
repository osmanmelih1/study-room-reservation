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
WORKDIR /app
RUN useradd --system --no-create-home app
COPY --from=build /app/target/*.jar app.jar
USER app
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
