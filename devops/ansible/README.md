# Ansible Bootstrap

This folder bootstraps the Oracle VM, deploys K3s, installs the API Helm release, and installs monitoring after the API is ready.

## First Run

```bash
cd devops/ansible
cp inventory.example.ini inventory.ini
# Replace the host with: terraform -chdir=../terraform/oracle output -raw ansible_inventory
ansible-galaxy collection install kubernetes.core community.general
ansible-playbook playbooks/bootstrap-k3s.yml
ansible-playbook playbooks/deploy-lfrs-api.yml
ansible-playbook playbooks/deploy-monitoring.yml
```

Before deploying the API, create an untracked `devops/helm/lfrs-api/values.prod.yaml` with the real image tag, hostnames, and `secrets.existingSecret`, or create the Kubernetes secret manually and keep `secrets.create=false`.

`deploy-monitoring.yml` intentionally waits for the API deployment to be ready before installing Prometheus/Grafana so the first scrape targets are real endpoints.
