#!/usr/bin/env bash
set -euo pipefail

devops_root="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
# Accept environment argument (defaults to prod)
env="${1:-prod}"
terraform_dir="$devops_root/terraform/environments/$env"

if [[ ! -d "$terraform_dir" ]]; then
  echo "Unsupported environment: $env" >&2
  exit 1
fi

if ! command -v terraform >/dev/null 2>&1; then
  echo "terraform is required on PATH" >&2
  exit 1
fi

if ! command -v gcloud >/dev/null 2>&1; then
  echo "gcloud is required on PATH" >&2
  exit 1
fi

ssh_command="$(terraform -chdir="$terraform_dir" output -raw ssh_command)"

read -r -d '' remote_command <<'EOF' || true
sudo bash -lc '
set -euo pipefail

for _ in $(seq 1 20); do
  url="$(journalctl -u cloudflared --no-pager -n 300 2>/dev/null | grep -oE "https://[-a-z0-9]+\\.trycloudflare\\.com" | tail -n 1 || true)"
  if [ -z "$url" ] && [ -f /var/log/cloudflared/cloudflared.log ]; then
    url="$(grep -oE "https://[-a-z0-9]+\\.trycloudflare\\.com" /var/log/cloudflared/cloudflared.log | tail -n 1 || true)"
  fi

  if [ -n "$url" ]; then
    printf "%s\\n" "$url"
    exit 0
  fi

  sleep 3
done

echo "cloudflared has not emitted a trycloudflare.com URL. Check systemctl status cloudflared on the VM." >&2
exit 1
'
EOF

echo "Reading the active temporary Cloudflare Quick Tunnel URL from the VM..."
eval "set -- ${ssh_command}"
exec "$@" --command="$remote_command"
