# LFRS DevOps

The deployed web stack is deliberately small: Docker Compose runs the Spring API and Angular/Nginx frontend on one private GCP VM. The API has no host port; only Nginx listens on `127.0.0.1:8080`. A host-managed Cloudflare Quick Tunnel forwards its temporary public URL to that loopback origin.

```text
temporary trycloudflare.com URL
        |
cloudflared systemd service
        |
127.0.0.1:8080 -> Angular/Nginx -> Spring API -> managed PostgreSQL
```

This removes Kubernetes, Helm, `kubectl`, ingress controllers, and K3s control-plane resource use. Ansible remains responsible for VM setup and deployments; Terraform keeps the private VM, IAP-only SSH, and required outbound NAT.

## Important limits

- Cloudflare Quick Tunnels do not require a Cloudflare account or a domain, but their URL can change whenever `cloudflared` restarts. Treat the URL as temporary demo/beta access, not a stable public address.
- The GCP VM remains private. Do not add an external IP or firewall rule for ports `8080`, `9090`, or `3000`.
- Cloud NAT is still required for a private VM to pull images, reach managed PostgreSQL/Gemini, and maintain the outbound Quick Tunnel connection. It is a billable GCP service.
- Prometheus and Grafana are included but disabled by default. An `e2-micro` has about 1 GiB of memory; enabling both can cause the application to be killed for memory pressure.

## First deployment

1. Provision the private VM with [Terraform](terraform/environments/prod/README.md).
2. Copy the rendered `ansible_inventory` Terraform output into `ansible/inventories/prod/hosts.ini`.
3. Bootstrap Docker Compose and the Quick Tunnel.

   ```bash
   cd devops/ansible
   ansible-playbook -i inventories/prod/hosts.ini playbooks/bootstrap-compose.yml
   ```

4. Create the untracked deployment environment file.

   ```bash
   cp devops/compose/environments/prod/.env.example devops/compose/environments/prod/.env
   ```

   Set database, authentication, admin, Gemini, and Grafana values. Keep the image names as `lfrs-api:go-live` and `lfrs-web:go-live` for local tarball deployments, or set registry tags if using a private container registry.

5. Compile and build the Docker images locally (replaces slow inside-Docker builds with ~18s local compilation):

   ```bash
   # Build both API and Web images
   ./devops/scripts/build-local-images.sh
   
   # Or build only one component (api / web)
   ./devops/scripts/build-local-images.sh api
   ```

6. Export the built images to tarballs:

   ```bash
   docker save lfrs-api:go-live | gzip > devops/compose/lfrs-api-go-live.tar.gz
   docker save lfrs-web:go-live | gzip > devops/compose/lfrs-web-go-live.tar.gz
   ```

7. Deploy the API and web services to the VM (supports selective service targets for fast updates):

   ```bash
   # Deploy both services
   bash devops/scripts/deploy-compose-stack.sh prod all
   
   # Deploy ONLY the API service (saves copy/load time for backend changes)
   bash devops/scripts/deploy-compose-stack.sh prod api
   
   # Deploy ONLY the Web frontend
   bash devops/scripts/deploy-compose-stack.sh prod web
   ```

   The deploy playbook starts Compose, confirms that the loopback web origin responds, then removes an existing K3s installation when `remove_legacy_k3s=true`. If `use_registry: true` is configured in group variables, it skips transferring the local tarballs and pulls the latest images directly from the registry.

8. Read the current public URL without restarting the tunnel.

   ```bash
   bash devops/scripts/get-quick-tunnel-url.sh prod
   ```

See [the complete runbook](runbooks/gcp-compose-bootstrap.md) for migration, validation, rollback, and private monitoring access.

## Optional monitoring

After confirming enough memory headroom, start Prometheus and Grafana with:

```bash
cd devops/ansible
ansible-playbook -i inventories/prod/hosts.ini playbooks/deploy-monitoring.yml -e monitoring_enabled=true
```

Both services bind to loopback only. Reach them through IAP SSH port forwarding; never route them through the Quick Tunnel. Their configuration lives in `compose/environments/prod/prometheus` and `compose/environments/prod/grafana`.

## Public-launch gate

The simplified infrastructure does not make the application safe to expose by itself. Before sharing even a temporary URL outside the team, complete the application security fixes already identified in the production review: remove default credentials and automatic production seeding, require a strong authentication signing secret, hash passwords, and enforce server-side authorization on every mutation. Rotate any values that were ever committed in deployment files.

## Folder map

- `terraform/environments/` — environment directories (dev, staging, prod) instantiating modules.
- `terraform/modules/` — reusable infrastructure blueprints.
- `ansible/inventories/` — host mapping and environment variables (dev, staging, prod).
- `compose/environments/` — runtime compose configurations (dev, staging, prod) with environment variables.
- `scripts` — deploy and temporary URL helpers.
- `runbooks` — first-time deployment, migration, rollback, and incident steps.
