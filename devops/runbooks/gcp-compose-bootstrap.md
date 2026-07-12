# GCP Compose bootstrap runbook

## Prerequisites

- A GCP project with billing enabled, Application Default Credentials, and IAP TCP forwarding permission.
- Terraform, Ansible, Docker image tags published to GHCR, `gcloud`, and a local SSH key.
- Managed PostgreSQL credentials, a Gemini key if the live assistant is enabled, a unique admin password, and a long random `LFRS_AUTH_SECRET`.
- A VM with enough free memory before optional monitoring is enabled.

## Deploy or migrate

1. Provision the VM.

   ```bash
   cd devops/terraform/gcp
   cp terraform.tfvars.example terraform.tfvars
   terraform init
   terraform apply
   terraform output -raw ansible_inventory
   ```

2. Copy the inventory output to `devops/ansible/inventory.ini` and bootstrap the VM.

   ```bash
   cd devops/ansible
   ansible-playbook -i inventory.ini playbooks/bootstrap-compose.yml
   ```

3. Create the local runtime environment file with immutable image tags and real secrets.

   ```bash
   cp devops/compose/.env.production.example devops/compose/.env.production
   ```

   Keep GHCR packages public for the simplest deployment. For private packages, authenticate Docker on the VM before running the deploy playbook; never put registry tokens in the Compose file.

4. Build the Docker images locally (replaces slow inside-container builds):

   ```bash
   # Build API and Web
   ./devops/scripts/build-local-images.sh
   
   # Or build only one component (api / web)
   ./devops/scripts/build-local-images.sh api
   ```

5. Export the built images to tarballs:

   ```bash
   docker save lfrs-api:go-live | gzip > devops/compose/lfrs-api-go-live.tar.gz
   docker save lfrs-web:go-live | gzip > devops/compose/lfrs-web-go-live.tar.gz
   ```

6. Deploy the Compose stack (supports selective targets `all`, `api`, or `web` for fast updates):

   ```bash
   # Deploy both services
   bash devops/scripts/deploy-compose-stack.sh prod all
   
   # Deploy ONLY the API backend
   bash devops/scripts/deploy-compose-stack.sh prod api
   ```

   The playbook validates the configuration, starts the API and Nginx, waits for `http://127.0.0.1:8080/`, then removes the legacy K3s runtime. Use `-e remove_legacy_k3s=false` for a rehearsal. If `use_registry: true` is enabled in variables, it pulls from the registry directly instead of loading local tarball files.

5. Retrieve the current temporary public URL.

   ```bash
   bash devops/scripts/get-quick-tunnel-url.sh
   ```

   Do not restart `cloudflared` just to retrieve this value: a Quick Tunnel can receive a new URL after restart.

## Verify

From the VM through IAP, confirm the frontend and backend health:

```bash
curl -fsS http://127.0.0.1:8080/ >/dev/null
docker compose --project-directory /opt/lfrs --env-file /opt/lfrs/.env -f /opt/lfrs/compose.production.yaml ps
```

Then verify that `/api` works through the temporary URL with a non-destructive request such as an item search. Do not use default seeded accounts in public testing.

## Optional monitoring

Enable monitoring only after observing stable memory use:

```bash
cd devops/ansible
ansible-playbook -i inventory.ini playbooks/deploy-monitoring.yml -e monitoring_enabled=true
```

Use IAP SSH port forwarding for `127.0.0.1:3000` (Grafana) and `127.0.0.1:9090` (Prometheus). If the VM becomes memory constrained, stop the profile:

```bash
sudo docker compose --project-directory /opt/lfrs --env-file /opt/lfrs/.env -f /opt/lfrs/compose.production.yaml --profile monitoring stop prometheus grafana
```

## Roll back

For an application-image rollback, change only `LFRS_API_IMAGE` and/or `LFRS_WEB_IMAGE` in the local untracked `.env.production` to the last known-good immutable SHA tag, then rerun `deploy-compose-stack.sh prod`.

This does not roll back database schema or data. Take a managed PostgreSQL backup before any schema migration, and keep database migration rollout separate from the container rollback.
