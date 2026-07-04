# Frontend Production Config And Helm TDD Evidence

## Source Plan

Derived from the implementation request for production Angular API URL injection and the `lfrs-api` Helm chart.

## User Journeys

- As a release operator, I want the Cloudflare Pages frontend to receive a real HTTPS API URL during build, so production users do not call localhost.
- As a platform operator, I want a Helm chart for the Spring Boot API, so the K3s deployment has repeatable env vars, secrets, probes, resources, service, and ingress.

## Task Report

- Production API URL validation: RED was `node --test web/scripts/configure-production-environment.test.mjs`, which failed because `configure-production-environment.mjs` did not exist. GREEN was `npm run test:config`, passing 6 tests for required URL, HTTPS, localhost rejection, path rejection, trailing slash normalization, and source generation.
- Angular build wiring: production file replacement now targets generated environment config, and CI invokes the generator before production build. GREEN was `LFRS_API_BASE_URL=https://api.example.com npm run configure:prod-env` plus `npm run build -- --configuration production` under Node `24.15.0`.
- Helm chart: chart templates define Deployment, Service, Ingress, optional ServiceAccount, chart-managed or existing Secret, Actuator probes, and resource defaults. Local validation parsed `Chart.yaml` and `values.yaml`; `helm lint` and `helm template` were not run because Helm is not installed in this environment.
