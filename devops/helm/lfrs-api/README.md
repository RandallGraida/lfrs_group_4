# LFRS API Helm Chart

This chart deploys the Spring Boot API container to K3s.

## Container Contract

- Container port: `8080`
- Runtime mode: `SPRING_PROFILES_ACTIVE=prod` and `LFRS_SERVER_MODE=true`
- Health probes: `/actuator/health/liveness` and `/actuator/health/readiness`
- Metrics endpoint: `/actuator/prometheus`
- Image tags: pass immutable tags such as `sha-<commit-sha>` through `image.tag`

## Required Values

Use `secrets.existingSecret` for an externally managed Kubernetes Secret, or let the chart create one from these values:

- `secrets.springDatasourceUrl`
- `secrets.springDatasourceUsername`
- `secrets.springDatasourcePassword`
- `secrets.geminiApiKey`

The Secret must expose these keys:

- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`
- `GEMINI_API_KEY`

## Example

```bash
helm upgrade --install lfrs-api devops/helm/lfrs-api \
  --namespace lfrs --create-namespace \
  --set image.repository=ghcr.io/OWNER/REPOSITORY/lfrs-api \
  --set image.tag=sha-0000000 \
  --set ingress.host=api.example.com \
  --set env.lfrsWebAllowedOrigins=https://example.pages.dev \
  --set secrets.existingSecret=lfrs-api-secrets \
  --set secrets.create=false
```

The `ingress.host` value should match the origin used by the frontend `LFRS_API_BASE_URL`, for example `https://api.example.com`. `env.lfrsWebAllowedOrigins` should include the Cloudflare Pages frontend origin so browser CORS requests are allowed.

## Monitoring

The Service includes Prometheus scrape annotations when `metrics.enabled=true`. After kube-prometheus-stack is installed, enable the CRD-backed monitor with `metrics.serviceMonitor.enabled=true`.

```bash
helm upgrade --install lfrs-api devops/helm/lfrs-api \
  --namespace lfrs \
  --set image.repository=ghcr.io/OWNER/REPOSITORY/lfrs-api \
  --set image.tag=sha-0000000 \
  --set secrets.existingSecret=lfrs-api-secrets \
  --set secrets.create=false \
  --set metrics.serviceMonitor.enabled=true
```

## Validation

```bash
helm lint devops/helm/lfrs-api \
  --set image.tag=sha-test \
  --set secrets.create=false \
  --set secrets.existingSecret=lfrs-api-secrets

helm template lfrs-api devops/helm/lfrs-api \
  --set image.tag=sha-test \
  --set secrets.create=false \
  --set secrets.existingSecret=lfrs-api-secrets
```
