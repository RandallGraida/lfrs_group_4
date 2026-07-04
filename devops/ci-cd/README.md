# CI/CD

This folder documents the GitHub Actions release flow.

## Backend CI

Workflow: `.github/workflows/backend-ci.yml`

Triggers:

- Pull requests that change backend files.
- Pushes to `main`, `master`, or `dev` that change backend files.

Checks:

- Set up Java 26.
- Run `./mvnw test`.
- Run `./mvnw clean package -DskipTests`.

## Backend Image Publishing

Workflow: `.github/workflows/backend-image.yml`

Triggers:

- Manual dispatch.
- Pushes to `main`, `master`, or `dev` that change backend container files.

Outputs:

- `ghcr.io/<owner>/<repo>/lfrs-api:sha-<commit-sha>`
- Branch tag for the source branch.
- `latest` only from the default branch.

This workflow publishes a multi-architecture `linux/amd64` and `linux/arm64` backend image to GHCR. ARM64 support is required for the default Oracle Always Free Ampere VM. Live deployment to K3s is handled by the Helm/Kubernetes phase.

## DevOps IaC CI

Workflow: `.github/workflows/devops-iac-ci.yml`

Triggers:

- Pull requests that change `devops/**`.
- Pushes to `main`, `master`, or `dev` that change `devops/**`.

Checks:

- Validate YAML syntax for workflows, Ansible, Helm values, and monitoring manifests.
- Run `terraform fmt -check`.
- Run `terraform init -backend=false` and `terraform validate`.
- Run `helm lint` and `helm template` for the LFRS API chart.
- Run Ansible syntax checks for K3s bootstrap, API deploy, and monitoring deploy playbooks.

This workflow is validation-only. It does not run `terraform apply`, connect to Oracle, or deploy to a live K3s cluster.

## Frontend CI

Workflow: `.github/workflows/frontend-ci.yml`

Triggers:

- Pull requests that change `web/**`.
- Pushes to `main`, `master`, or `dev` that change `web/**`.

Checks:

- Set up Node 24.
- Run `npm ci`.
- Run `npm run test:unit`.
- Run `npm run test:config`.
- Generate the production Angular environment with `LFRS_API_BASE_URL`.
- Run `npm run build -- --configuration production` with `NG_BUILD_MAX_WORKERS=1`.

## Frontend Cloudflare Pages Deployment

Workflow: `.github/workflows/frontend-cloudflare-pages.yml`

Triggers:

- Manual dispatch.
- Pushes to `main`, `master`, or `dev` that change `web/**`.

Deployment output:

- Angular production build from `web/dist/lfrs-web/browser`.
- Cloudflare Pages project named by `CLOUDFLARE_PROJECT_NAME`.
- API origin injected from `LFRS_API_BASE_URL` before the Angular production build.

## Required Secrets

- `CLOUDFLARE_API_TOKEN`
- `CLOUDFLARE_ACCOUNT_ID`
- `CLOUDFLARE_PROJECT_NAME`
- `LFRS_API_BASE_URL`

Secrets must be stored in GitHub Actions secrets, not in workflow files.
