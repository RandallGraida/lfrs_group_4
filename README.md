# Lost and Found Reporting System (LFRS) - Group 4

![Java 24](https://img.shields.io/badge/Java-24-ED8B00.svg?style=for-the-badge&logo=openjdk&logoColor=white)
![JavaFX 21](https://img.shields.io/badge/JavaFX-21-2C3E50.svg?style=for-the-badge&logo=java&logoColor=white)
![Spring Boot 3.5](https://img.shields.io/badge/Spring_Boot-3.5.14-6DB33F?style=for-the-badge&logo=Spring%20Boot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-42.7-336791?style=for-the-badge&logo=PostgreSQL&logoColor=white)
![SQLite](https://img.shields.io/badge/SQLite-3.45-003B57?style=for-the-badge&logo=SQLite&logoColor=white)

A high-performance, modular JavaFX and Spring Boot hybrid desktop application designed to bridge the gap between scattered social media reports and unresolved lost item cases on campus. The system supports full JPMS modularity, automated ownership matching, Month-over-Month trend analytics, seamless database routing, and a Gemini-backed AI chatbot for grounded lost-and-found assistance.

---

## 🏗️ Dual Execution Architecture

The LFRS application operates in two distinct operational configurations depending on startup variables:

```mermaid
graph TD
    A[JavaFX Desktop Client] -- "HTTP REST (Default/Client Mode)" --> B[GCP Docker Compose Spring Boot REST API]
    B -- "JDBC (PostgreSQL)" --> C[(Neon PostgreSQL DB)]
    A -- "Direct JDBC (Standalone Mode)" --> D[(Local SQLite DB)]
```

1. **Standalone Mode (Direct JDBC)**: Directly connects to a local, zero-config SQLite offline database (`src/main/java/org/example/lfrs_group_4_oop/database/lfrs.db`).
2. **HTTP Client-Server Mode (Default)**: Launches the JavaFX client as a lightweight, zero-local-DB footprint REST client. It connects to your remote Spring Boot server hosted in the cloud over HTTP REST APIs.

### Web Frontend
The Angular web client lives in the separate `web/` workspace and talks to the same Spring Boot `/api` backend.

```bash
cd web
npm install
npm start
```

The browser app is deployed independently from the JavaFX jar so both clients can evolve without sharing UI code.

For automated browser verification:

```bash
cd web
npm run test:e2e
```

That command launches the backend and frontend together and runs the live full-stack Playwright journey against the real Spring API. Use `npm run test:e2e:mocked` when you want the existing browser-only mocks instead.

---

## 🛠️ Getting Started & Run Commands

### Prerequisites
* **Java SDK 24** or higher
* **Maven 3.8+** (or use the included Maven Wrapper `./mvnw`)

### 1. Running the Desktop Application

#### **A. Instant Client Mode (Default)**
By default, the application is pre-configured to connect directly to your live production cloud backend. Simply run:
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

## 🤖 Gemini AI Chatbot

The Dashboard includes a floating **LFRS Assistant** chatbot powered by the Spring Boot `/api/ai/chat` endpoint and Google Gemini API. The chatbot helps users ask about likely matching lost/found records and claim/reporting guidance while staying grounded in LFRS database candidates and policy.

Frontend behavior:
* Gemini is exposed through the chatbot only; the previous Dashboard **AI Search** button has been removed.
* Chat sends run asynchronously and show an in-chat `Thinking...` assistant bubble while the AI response is pending.
* Chat bubbles use the normal dashboard chat UI and display backend responses without raw database-row styling.

Backend behavior:
* `AiService` extracts intent, loads/ranks LFRS candidate records, and prompts Gemini to answer only from those records plus policy.
* Responses avoid private reporter data, raw pipe-delimited rows, Markdown asterisks/bold, and vague record counts.
* Gemini quota/rate-limit failures fall back to a deterministic, database-grounded response format.

### Gemini Environment Variables

Configure these in local shell or the untracked Compose production environment file:

| Variable Key | Required | Default | Description |
| :--- | :--- | :--- | :--- |
| `GEMINI_API_KEY` | Yes | none | Google Gemini API key used by `/api/ai/chat`. |
| `GEMINI_MODEL` | No | `gemini-3.5-flash` | Gemini model name. |
| `GEMINI_API_BASE_URL` | No | `https://generativelanguage.googleapis.com/v1beta/models` | Gemini API base URL. |

---

## 🚀 Cloud Deployment Configuration (GCP Compute Engine + Docker Compose + Quick Tunnel + Neon PostgreSQL)

The Spring Boot backend and Angular web client run through Docker Compose on a private GCP Compute Engine VM. Neon provides PostgreSQL, and a Cloudflare Quick Tunnel forwards a temporary public URL to the loopback-only Angular/Nginx origin. The Spring API remains internal to the Docker network.

### Required Runtime Variables

Set these in the untracked `devops/compose/.env.production` file:

| Variable Key | Value | Description |
| :--- | :--- | :--- |
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://<neon-host>:5432/<database>` | JDBC URL for the external Neon PostgreSQL database. |
| `SPRING_DATASOURCE_USERNAME` | `<neon-username>` | Database username. |
| `SPRING_DATASOURCE_PASSWORD` | `<neon-password>` | Database password. |
| `GEMINI_API_KEY` | Your Gemini key | Enables live Gemini chatbot responses. |
| `GEMINI_MODEL` | `gemini-3.5-flash` | Optional Gemini model override. |
| `GEMINI_API_BASE_URL` | `https://generativelanguage.googleapis.com/v1beta/models` | Optional Gemini API base URL override. |
| `LFRS_AUTH_SECRET` | long random value | Required signing secret for authenticated production sessions. |
| `LFRS_ADMIN_PASSWORD` | unique random value | Initial administrator password; do not use a documented default. |
| `GRAFANA_ADMIN_PASSWORD` | unique random value | Required only when optional monitoring is enabled. |

Compose sets `SPRING_PROFILES_ACTIVE=prod` and `LFRS_SERVER_MODE=true`. Nginx binds to `127.0.0.1:8080`, proxies `/api` and `/uploads` to the API service, and the Quick Tunnel forwards only to that loopback origin. Its `trycloudflare.com` URL is temporary and changes when the tunnel restarts. See [devops/README.md](devops/README.md) for the deployment and safety checklist.

---

## 🔑 Development seed data

Seed accounts are for isolated local development only. Do not publish, deploy, or share default credentials. Before any public exposure, disable automatic production seeding and create a unique administrator account through a controlled setup process.
