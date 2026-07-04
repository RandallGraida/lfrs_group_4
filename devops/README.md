# LFRS DevOps

This folder contains the go-live DevOps plan and infrastructure workspace for the LFRS Spring Boot API and Angular web client.

JavaFX remains a local desktop client and is not deployed through this cloud workflow.

## Target Architecture

The free-tier deployment target is:

- Oracle Always Free VM for backend compute.
- K3s as the lightweight single-node Kubernetes runtime.
- Spring Boot API deployed to K3s with Docker and Helm.
- Managed PostgreSQL through Neon Free as the preferred database, with Supabase Free as an alternative.
- Cloudflare Pages for the Angular web client.
- Prometheus and Grafana OSS for in-cluster monitoring.
- GitHub Actions for CI/CD.
- Terraform for Oracle infrastructure provisioning.
- Ansible or repeatable shell automation for VM and K3s bootstrap.

GCP free-tier VM can be used as a fallback compute provider, but Oracle Always Free is the default because it is the strongest persistent free compute option for this project.

## Free-Tier Reality

The DevOps tools are free to use:

- Terraform CLI
- Docker Engine
- K3s and Kubernetes
- Helm
- Prometheus
- Grafana OSS

The hosted services are free only within their plan limits:

- Oracle Always Free compute, networking, and storage must stay within Always Free limits.
- Neon Free or Supabase Free PostgreSQL must stay within storage, compute, and usage limits.
- Cloudflare Pages must stay within the free static hosting limits.
- GitHub Actions is free for public repositories and limited for private repositories.

Use billing alerts and resource limits before exposing the system publicly.

## Deployment Flow

1. Provision Oracle infrastructure with Terraform.
2. Bootstrap the VM with Ansible or documented shell commands.
3. Install K3s on the Oracle VM.
4. Build the Spring Boot backend Docker image from the existing root `Dockerfile`.
5. Push the image to a container registry.
6. Deploy the backend to K3s with the `helm/lfrs-api` chart.
7. Store PostgreSQL and Gemini credentials as Kubernetes secrets.
8. Deploy Prometheus and Grafana OSS for monitoring.
9. Build and deploy the Angular app to Cloudflare Pages.
10. Run public API, frontend, and monitoring smoke checks.

## Required Runtime Secrets

Do not commit these values to the repository:

- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`
- `GEMINI_API_KEY`
- `GEMINI_MODEL`
- `GEMINI_API_BASE_URL`
- Container registry username/token
- Oracle SSH private key
- Cloudflare API token
- Cloudflare account/project identifiers

The backend production profile already reads PostgreSQL settings from `src/main/resources/application-prod.properties`.

## Go-Live Checklist

- Domain points the Angular frontend to Cloudflare Pages.
- API domain points to the Oracle VM public endpoint.
- HTTPS is enabled for frontend and backend.
- Oracle firewall/security rules expose only required ports.
- K3s node is healthy.
- Backend pod readiness and liveness probes pass.
- Spring Boot connects to PostgreSQL using production secrets.
- Docker images are tagged with immutable commit SHAs.
- Helm rollback is verified.
- Prometheus scrapes backend and node metrics.
- Grafana dashboards show live API and node health.
- Public smoke tests pass for authentication, item search/reporting, and AI chatbot fallback.
- Billing alerts are enabled for Oracle, PostgreSQL hosting, Cloudflare, and GitHub Actions.

## Folder Map

- `terraform/oracle` - Oracle Cloud infrastructure definitions.
- `ansible` - VM bootstrap and K3s installation automation.
- `docker` - Container build notes and image publishing conventions.
- `helm/lfrs-api` - Spring Boot API Kubernetes release chart.
- `kubernetes` - Cluster-level manifests and operational notes.
- `monitoring/prometheus` - Prometheus scrape configuration and install notes.
- `monitoring/grafana` - Grafana dashboard and datasource notes.
- `ci-cd` - GitHub Actions release flow notes.
- `runbooks` - Operator checklists for deploy, rollback, incidents, and restore.
