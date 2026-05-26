# ==============================================================================
# STAGE 1: Build the JavaFX JPro application
# ==============================================================================
FROM eclipse-temurin:21-jdk-jammy AS builder

# Set the working directory
WORKDIR /app

# Copy the Maven Wrapper and pom.xml first to cache dependencies
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw

# Download dependencies (offline mode to speed up rebuilds)
RUN ./mvnw dependency:go-offline || true

# Copy the rest of the source code
COPY src/ src/

# Build the JPro release package
RUN ./mvnw clean one.jpro:jpro-maven-plugin:release

# ==============================================================================
# STAGE 2: Create the lightweight runtime container
# ==============================================================================
FROM eclipse-temurin:21-jre-jammy

# Install necessary libraries for JavaFX/Headless environment
RUN apt-get update && apt-get install -y \
    libgtk-3-0 \
    libx11-6 \
    libxext6 \
    libxrender1 \
    libxtst6 \
    unzip \
    && rm -rf /var/lib/apt/lists/*

WORKDIR /app

# Copy the JPro zip package from builder
# We use a wildcard to copy the generated zip file dynamically
COPY --from=builder /app/target/*jpro.zip /app/

# Extract the zip file and remove it
RUN unzip *jpro.zip && rm *jpro.zip

# Find the unzipped directory, rename it to 'jpro-app', and make start script executable
RUN mv /app/*-jpro /app/jpro-app && chmod +x /app/jpro-app/bin/start.sh

WORKDIR /app/jpro-app

# Expose port 8080 (default JPro port)
EXPOSE 8080

# Run JPro server
# We use 'exec' so the Java process runs as PID 1 to receive termination signals gracefully
CMD ["./bin/start.sh"]
