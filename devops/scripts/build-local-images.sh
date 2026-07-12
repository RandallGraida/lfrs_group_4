#!/usr/bin/env bash
set -euo pipefail

# Find project root directory
script_dir="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
project_root="$(cd "$script_dir/../.." && pwd)"
cd "$project_root"

# Accept argument for which image to build (api, web, or both)
target="${1:-all}"

echo "Building local assets and Docker images..."

# Build API backend
if [[ "$target" == "all" || "$target" == "api" ]]; then
  echo "==> Compiling Java API locally..."
  ./mvnw clean package -DskipTests

  echo "==> Building lfrs-api:go-live container..."
  docker build -t lfrs-api:go-live -f Dockerfile.prebuilt .
fi

# Build Angular frontend
if [[ "$target" == "all" || "$target" == "web" ]]; then
  echo "==> Building Angular Web client locally..."
  cd "$project_root/web"
  
  # Ensure node_modules are installed
  if [ ! -d "node_modules" ]; then
    echo "node_modules not found, running npm ci..."
    npm ci
  fi

  npm run configure:prod-env
  npm run build -- --configuration production

  echo "==> Building lfrs-web:go-live container..."
  cd "$project_root"
  docker build -t lfrs-web:go-live -f web/Dockerfile.prebuilt ./web
fi

echo "==> Docker build(s) complete!"
