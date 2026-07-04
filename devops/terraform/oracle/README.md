# Oracle Terraform

This workspace provisions the Oracle Cloud resources for the single-node K3s backend deployment.

## Resources

- Oracle Always Free ARM VM, defaulting to `VM.Standard.A1.Flex`.
- VCN, public subnet, internet gateway, route table, and network security group.
- Public HTTP/HTTPS ingress for Traefik.
- Restricted SSH and K3s API access from operator CIDR blocks.
- Public IP and Ansible inventory outputs.

## Usage

```bash
cd devops/terraform/oracle
cp terraform.tfvars.example terraform.tfvars
terraform init
terraform plan
terraform apply
terraform output -raw ansible_inventory
```

Do not commit real `terraform.tfvars`, Terraform state, OCI keys, or generated kubeconfig files.
