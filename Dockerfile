# Stage 1: Build the application fat JAR
FROM eclipse-temurin:24-jdk AS builder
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
FROM eclipse-temurin:24-jre
WORKDIR /app

# Copy the built jar from the builder stage
COPY --from=builder /app/target/lfrs_group_4_oop-1.0-SNAPSHOT.jar app.jar

# Expose default port
EXPOSE 8080

# Run the Spring Boot application under the production profile
ENTRYPOINT ["java", "-Dspring.profiles.active=prod", "-jar", "app.jar"]
