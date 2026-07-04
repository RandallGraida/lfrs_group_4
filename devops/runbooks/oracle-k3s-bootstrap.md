# Oracle K3s Bootstrap Runbook

## Prerequisites

- OCI API key and compartment access.
- Operator public SSH key.
- Terraform, Ansible, kubectl, and Helm installed locally.
- GHCR image tag for `lfrs-api`.
- External PostgreSQL and Gemini credentials.

## Steps

1. Provision infrastructure.
   ```bash
   cd devops/terraform/oracle
   cp terraform.tfvars.example terraform.tfvars
   terraform init
   terraform apply
   terraform output -raw ansible_inventory
   ```

2. Create `devops/ansible/inventory.ini` from the Terraform inventory output.

3. Bootstrap K3s.
   ```bash
   cd devops/ansible
   ansible-galaxy collection install kubernetes.core community.general
   ansible-playbook playbooks/bootstrap-k3s.yml
   ```

4. Create the `lfrs-api-secrets` Kubernetes secret or an untracked Helm values file.

5. Deploy the API.
   ```bash
   ansible-playbook playbooks/deploy-lfrs-api.yml
   ```

6. Point the API DNS record at the Terraform `public_ip` output and confirm TLS issuance.

7. Deploy monitoring only after the API deployment is ready.
   ```bash
   ansible-playbook playbooks/deploy-monitoring.yml
   ```

8. Confirm Prometheus target health and Grafana dashboards.
   ```bash
   KUBECONFIG=../kubernetes/kubeconfig-lfrs kubectl -n monitoring port-forward svc/kube-prometheus-stack-grafana 3000:80
   ```
