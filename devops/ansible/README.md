# Ansible deployment

Ansible keeps the VM configuration repeatable without retaining a Kubernetes layer. It installs Docker Engine, Docker Compose, a persistent Cloudflare Quick Tunnel systemd service, and a 2 GiB swap file for the small VM profile.

## Bootstrap

```bash
cd devops/ansible
# Copy inventory config from prod environment (or staging/dev)
# Replace the host line with: terraform -chdir=../terraform/environments/prod output -raw ansible_inventory
ansible-playbook -i inventories/prod/hosts.ini playbooks/bootstrap-compose.yml
```

`bootstrap-compose.yml` points `cloudflared` at `http://127.0.0.1:8080`. It does not install, configure, or expose Kubernetes.

## Deploy

Create `devops/compose/environments/prod/.env` from the tracked example, then run:

```bash
# Deploy both services
bash ../scripts/deploy-compose-stack.sh prod all

# Deploy ONLY the API backend
bash ../scripts/deploy-compose-stack.sh prod api

# Deploy ONLY the Web frontend
bash ../scripts/deploy-compose-stack.sh prod web
```

The deploy playbook copies the Compose definition and secret environment file to `/opt/lfrs`, validates it without logging secrets, pulls the API and web images, and waits for Nginx to respond on loopback. It then executes `/usr/local/bin/k3s-uninstall.sh` only when that legacy script exists and `remove_legacy_k3s=true`.

Set `-e remove_legacy_k3s=false` for a rehearsal that must preserve a running legacy cluster.

## Monitoring

Prometheus and Grafana are optional and stopped by default:

```bash
ansible-playbook -i inventories/prod/hosts.ini playbooks/deploy-monitoring.yml -e monitoring_enabled=true
```

Use this only after checking VM memory. The services bind to loopback and must be accessed with IAP port forwarding.
