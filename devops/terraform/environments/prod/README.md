# GCP Terraform

This workspace provisions one private Ubuntu VM for the Docker Compose deployment. It creates a custom VPC, private subnet, IAP-only SSH firewall rule, and Cloud NAT for outbound connectivity. The VM has no public IP.

The default free-tier profile remains intentionally constrained:

- `e2-micro` Compute Engine VM
- `us-central1`, `us-west1`, or `us-east1`
- 30 GB standard persistent disk

Cloud NAT is billable, but a private VM needs it to install packages, pull container images, connect to managed PostgreSQL/Gemini, and keep the outbound Quick Tunnel alive.

## Usage

```bash
cd devops/terraform/environments/prod
cp terraform.tfvars.example terraform.tfvars
terraform init
terraform plan
terraform apply
terraform output -raw ansible_inventory
terraform output -raw ssh_command
```

Copy the inventory output to `devops/ansible/inventories/prod/hosts.ini` before running Ansible.

An existing VM created by the former configuration is preserved by a Terraform `moved` block. Keep its current `instance_name` and `instance_network_tag` in your untracked `terraform.tfvars` during this migration; changing either can replace the VM. The obsolete K3s API firewall is intentionally removed by the next `terraform apply`.

Do not commit `terraform.tfvars`, Terraform state, generated SSH material, or Compose environment files.
