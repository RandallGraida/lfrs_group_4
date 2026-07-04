# Stage 1: Build the Spring Boot fat JAR.
FROM eclipse-temurin:26-jdk AS builder
WORKDIR /app

# Cache Maven dependencies by copying pom.xml and maven wrapper first
COPY .mvn .mvn
COPY mvnw pom.xml ./
RUN chmod +x mvnw
RUN ./mvnw dependency:go-offline -B

# Copy source code and build the package (skipping UI tests to avoid headless graphical errors)
COPY src ./src
RUN ./mvnw clean package -DskipTests

# Stage 2: Create a lightweight runtime image
FROM eclipse-temurin:26-jre
WORKDIR /app

# Copy the built jar from the builder stage
COPY --from=builder /app/target/lfrs_group_4_oop-1.0-SNAPSHOT.jar app.jar

# Expose default port
EXPOSE 8080

# Force the hybrid launcher into backend mode for cloud containers.
ENV SPRING_PROFILES_ACTIVE=prod
ENV LFRS_SERVER_MODE=true

# Run the Spring Boot API under the production profile.
ENTRYPOINT ["java", "--enable-preview", "-Djava.awt.headless=true", "-jar", "app.jar"]
