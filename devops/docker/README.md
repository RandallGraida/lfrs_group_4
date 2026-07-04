# Docker

The backend image source is the root `Dockerfile`.

## Image Contract

- Image name: `ghcr.io/<owner>/<repo>/lfrs-api`.
- Deploy tag: `sha-<commit-sha>`.
- Convenience tag: `latest`, only from the default branch.
- Exposed port: `8080`.
- Runtime profile: `prod`.
- Runtime mode: backend server mode through `LFRS_SERVER_MODE=true`.
- Health endpoint: `/actuator/health`.

JavaFX desktop packaging is not part of the Docker deployment path.

## Required Runtime Environment

Set these values through Kubernetes secrets, local shell variables, or the deployment platform:

- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`
- `GEMINI_API_KEY`
- `GEMINI_MODEL`
- `GEMINI_API_BASE_URL`
- `LFRS_WEB_ALLOWED_ORIGINS`

`SPRING_PROFILES_ACTIVE=prod` and `LFRS_SERVER_MODE=true` are already set by the image.

## Local Build

```bash
docker build -t lfrs-api:local .
```

## Local Run

```bash
docker run --rm \
  -p 8080:8080 \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://host.docker.internal:5432/lfrs \
  -e SPRING_DATASOURCE_USERNAME=postgres \
  -e SPRING_DATASOURCE_PASSWORD=postgres \
  -e LFRS_WEB_ALLOWED_ORIGINS=http://localhost:4200 \
  lfrs-api:local
```

## Smoke Check

```bash
curl http://localhost:8080/actuator/health
```

The expected response should report the application health as `UP`.
