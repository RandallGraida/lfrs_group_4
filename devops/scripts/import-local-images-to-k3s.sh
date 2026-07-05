#!/usr/bin/env bash
set -euo pipefail

devops_root="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
repo_root="$(cd "$devops_root/.." && pwd)"

project_id="${GCP_PROJECT_ID:-pup-lost-and-found-system}"
zone="${GCP_ZONE:-us-central1-a}"
instance="${GCP_INSTANCE:-lfrs-k3s}"
ssh_key_file="${GCP_SSH_KEY_FILE:-$HOME/.ssh/lfrs-gcp}"
api_image="${LFRS_API_IMAGE:-ghcr.io/randallgraida/lfrs_group_4/lfrs-api:main}"
web_image="${LFRS_WEB_IMAGE:-ghcr.io/randallgraida/lfrs_group_4/lfrs-web:main}"
remote_tar="/tmp/lfrs-images.tar"

require_command() {
  if ! command -v "$1" >/dev/null 2>&1; then
    echo "$1 is required on PATH" >&2
    exit 1
  fi
}

require_command docker
require_command gcloud

image_tar="$(mktemp "${TMPDIR:-/tmp}/lfrs-images.XXXXXX.tar")"
trap 'rm -f "$image_tar"' EXIT

echo "Building backend image: $api_image"
docker build --no-cache -t "$api_image" "$repo_root"

echo "Building web image: $web_image"
docker build --no-cache -t "$web_image" "$repo_root/web"

echo "Saving images to $image_tar"
docker save "$api_image" "$web_image" -o "$image_tar"

echo "Copying image archive to $instance through IAP"
gcloud compute scp "$image_tar" "$instance:$remote_tar" \
  --project="$project_id" \
  --zone="$zone" \
  --tunnel-through-iap \
  --ssh-key-file="$ssh_key_file"

echo "Importing images into K3s containerd"
gcloud compute ssh "$instance" \
  --project="$project_id" \
  --zone="$zone" \
  --tunnel-through-iap \
  --ssh-key-file="$ssh_key_file" \
  --command="sudo k3s ctr images import '$remote_tar' && rm -f '$remote_tar'"

echo "Imported images into K3s:"
echo "  $api_image"
echo "  $web_image"

