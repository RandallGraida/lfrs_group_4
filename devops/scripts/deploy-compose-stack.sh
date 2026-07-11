#!/usr/bin/env bash
set -euo pipefail

devops_root="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
ansible_dir="$devops_root/ansible"

# Accept environment argument (defaults to prod)
env="${1:-prod}"

inventory="$ansible_dir/inventories/$env/hosts.ini"
environment_file="$devops_root/compose/environments/$env/.env"

if ! command -v ansible-playbook >/dev/null 2>&1; then
  echo "ansible-playbook is required on PATH" >&2
  exit 1
fi

if [[ ! -d "$ansible_dir/inventories/$env" ]]; then
  echo "Unsupported environment: $env" >&2
  exit 1
fi

if [[ ! -f "$inventory" ]]; then
  echo "Ansible inventory not found for environment '$env': $inventory" >&2
  exit 1
fi

if [[ ! -f "$environment_file" ]]; then
  echo "Environment config file not found for environment '$env': $environment_file" >&2
  echo "Ensure you have created it from the environment's template file first." >&2
  exit 1
fi

echo "Deploying to environment: $env"
ansible-playbook -i "$inventory" "$ansible_dir/playbooks/deploy-compose.yml"

echo "The Compose API and web services for '$env' are running on the VM."
echo "Run devops/scripts/get-quick-tunnel-url.sh $env to print the current temporary public URL."
