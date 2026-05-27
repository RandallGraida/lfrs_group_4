# Lost and Found Reporting System (LFRS) - Group 4

![Java 24](https://img.shields.io/badge/Java-24-ED8B00.svg?style=for-the-badge&logo=openjdk&logoColor=white)
![JavaFX 21](https://img.shields.io/badge/JavaFX-21-2C3E50.svg?style=for-the-badge&logo=java&logoColor=white)
![Spring Boot 3.5](https://img.shields.io/badge/Spring_Boot-3.5.14-6DB33F?style=for-the-badge&logo=Spring%20Boot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-42.7-336791?style=for-the-badge&logo=PostgreSQL&logoColor=white)
![SQLite](https://img.shields.io/badge/SQLite-3.45-003B57?style=for-the-badge&logo=SQLite&logoColor=white)

A high-performance, modular JavaFX and Spring Boot hybrid desktop application designed to bridge the gap between scattered social media reports and unresolved lost item cases on campus. The system supports full JPMS modularity, automated ownership matching, Month-over-Month trend analytics, and seamless database routing.

---

## 🏗️ Dual Execution Architecture

The LFRS application operates in two distinct operational configurations depending on startup variables:

```mermaid
graph TD
    A[JavaFX Desktop Client] -- "HTTP REST (Default/Client Mode)" --> B[Railway Spring Boot REST API]
    B -- "JDBC (PostgreSQL)" --> C[(Railway PostgreSQL DB)]
    A -- "Direct JDBC (Standalone Mode)" --> D[(Local SQLite DB)]
```

1. **Standalone Mode (Direct JDBC)**: Directly connects to a local, zero-config SQLite offline database (`src/main/java/org/example/lfrs_group_4_oop/database/lfrs.db`).
2. **HTTP Client-Server Mode (Default)**: Launches the JavaFX client as a lightweight, zero-local-DB footprint REST client. It connects to your remote Spring Boot server hosted in the cloud over HTTP REST APIs.

---

## 🛠️ Getting Started & Run Commands

### Prerequisites
* **Java SDK 24** or higher
* **Maven 3.8+** (or use the included Maven Wrapper `./mvnw`)

### 1. Running the Desktop Application

#### **A. Instant Client Mode (Default)**
By default, the application is pre-configured to connect directly to your live production cloud database on Railway. Simply run:
```bash
./mvnw clean javafx:run
```
*(No local database installation or server setup is required!)*

#### **B. Standalone Mode (Offline SQLite)**
To run the desktop application completely offline using the local SQLite database, pass the client mode override parameter:
```bash
./mvnw clean javafx:run -DLFRS_CLIENT_MODE=false
```

---

### 2. Building a Standalone Shareable Application (.JAR)

To package the entire project into a single, double-clickable executable JAR file that you can send to other users:

1. **Package the project**:
   ```bash
   ./mvnw clean package -DskipTests
   ```
2. **Locate and Share**:
   Go to your `target/` directory and grab the generated file:
   📁 **`target/lfrs_group_4_oop-1.0-SNAPSHOT.jar`**
3. **Run on any Computer**:
   Send this file to anyone. They can download it on their computer and **double-click it to run instantly!** 
   * *The smart launcher (`AppLauncher.java`) will automatically detect their desktop screen, bypass command-line setups, and launch the graphical interface connected directly to the cloud server.*

---

### 3. Running the Server Locally

If you want to run the Spring Boot REST server on your local machine:
```bash
./mvnw spring-boot:run
```
The server will boot on `http://localhost:8080` and expose the REST endpoints under `/api`.

To configure your JavaFX Desktop Client to talk to your **local server** instead of the cloud, run:
```bash
./mvnw clean javafx:run -DLFRS_BACKEND_URL=http://localhost:8080
```

---

## 🚀 Cloud Deployment Configuration (Railway + PostgreSQL)

The Spring Boot backend is optimized to deploy seamlessly as a Docker container on [Railway](https://railway.app). 

### Required Railway Environment Variables
When linking your GitHub repository to Railway, configure these variables in your Spring Boot service card under **Variables**:

| Variable Key | Value | Description |
| :--- | :--- | :--- |
| `SPRING_PROFILES_ACTIVE` | `prod` | Tells Spring Boot to load production settings. |
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://${{Postgres.PGHOST}}:${{Postgres.PGPORT}}/${{Postgres.PGDATABASE}}` | Dynamically maps your Railway PostgreSQL host. |
| `SPRING_DATASOURCE_USERNAME` | `${{Postgres.PGUSER}}` | Maps the database username. |
| `SPRING_DATASOURCE_PASSWORD` | `${{Postgres.PGPASSWORD}}` | Maps the database password. |

---

## 🔑 Default Seed Credentials & Roles

The system automatically initializes and seeds PostgreSQL and SQLite databases with high-fidelity test records and admin credentials on the first run.

### 👤 Admin User (Full Access)
* **Email**: `randall.graida@gmail.com`
* **Password**: `randall123`
* **Role**: `Administrator`

### 👥 Standard Users (Default Access)
* **Email**: `john.doe@example.com` | **Password**: `john123`
* **Email**: `jane.smith@example.com` | **Password**: `jane123`
