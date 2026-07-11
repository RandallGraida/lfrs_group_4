# Stage 1: Build the Spring Boot fat JAR.
FROM eclipse-temurin:24-jdk AS builder
WORKDIR /app

# Copy the Maven wrapper before the source tree.
COPY .mvn .mvn
COPY mvnw pom.xml ./
RUN chmod +x mvnw

# Trigger offline resolution of dependencies so Docker can cache them
RUN ./mvnw dependency:go-offline -B

# Copy source code and build the package (skipping UI tests to avoid headless graphical errors)
COPY src ./src
RUN ./mvnw clean package -DskipTests

# Stage 2: Create a lightweight runtime image
FROM eclipse-temurin:24-jre
WORKDIR /app

# The Compose deployment uses the readiness endpoint to gate the web container.
RUN apt-get update \
    && apt-get install --yes --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/*

# Copy the built jar from the builder stage
COPY --from=builder /app/target/lfrs_group_4_oop-1.0-SNAPSHOT.jar app.jar

# Expose default port
EXPOSE 8080

# Force the hybrid launcher into backend mode for cloud containers.
ENV SPRING_PROFILES_ACTIVE=prod
ENV LFRS_SERVER_MODE=true

HEALTHCHECK --interval=30s --timeout=5s --start-period=90s --retries=3 \
  CMD curl --fail --silent http://127.0.0.1:8080/actuator/health/readiness || exit 1

# Run the Spring Boot API under the production profile.
ENTRYPOINT ["java", "--enable-preview", "-Djava.awt.headless=true", "-jar", "app.jar"]
