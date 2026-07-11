# Compose Quick Tunnel Monitoring TDD Evidence

## Source plan

Derived from the DevOps-reduction plan and the request to use a Cloudflare Quick Tunnel, retain Ansible, remove K3s, and retain Prometheus/Grafana when resources permit.

## User journeys

- As an operator, I can deploy the Spring API and Angular/Nginx frontend to one private VM without Kubernetes or Helm.
- As an operator, I can publish only the loopback web origin through a temporary Quick Tunnel while the API remains private.
- As an operator, I can enable private Prometheus and Grafana only after confirming the VM has enough memory.

## Task report

| # | Guaranteed behavior | Test or validation | Type | Result | Evidence |
|---|---|---|---|---|---|
| 1 | The API has no host port, only Nginx binds to loopback, and monitoring uses an opt-in profile. | `node --test devops/tests/compose-deployment-contract.test.mjs` | Configuration contract | PASS | 3 passing subtests |
| 2 | Nginx proxies `/api` and `/uploads` to the Compose `api` service, and waits for Spring readiness. | `node --test devops/tests/compose-deployment-contract.test.mjs` | Configuration contract | PASS | 3 passing subtests |
| 3 | Ansible installs Docker/Compose and a checksum-pinned Quick Tunnel client, without K3s, Helm, or `kubectl`. | `ansible-playbook --syntax-check -i inventory.example.ini playbooks/bootstrap-compose.yml` | Syntax | PASS | Playbook parsed successfully |
| 4 | Terraform removes the K3s API firewall and control-plane outputs while preserving the existing VM resource through a moved block. | `terraform -chdir=devops/terraform/gcp fmt -check -recursive` and `terraform -chdir=devops/terraform/gcp validate` | Infrastructure validation | PASS | Formatting clean; configuration valid |
| 5 | The secret-free production template renders as valid Compose. | `LFRS_RUNTIME_ENV_FILE=.env.production.example docker compose --env-file devops/compose/.env.production.example -f devops/compose/compose.production.yaml config --quiet` | Compose validation | PASS | Exit code 0 |

## RED and GREEN evidence

The initial contract run failed because the Compose file and Compose Ansible playbooks did not exist and Terraform still declared the K3s firewall. Follow-up RED runs caught the unpinned `cloudflared` download, the stale Nginx `lfrs-api` upstream name, and the missing Spring readiness dependency. After each minimal change, the same contract test passed.

`node --test --experimental-test-coverage devops/tests/compose-deployment-contract.test.mjs` passed with 100% lines, branches, and functions for the contract test file.

No TDD checkpoint commits were created: the worktree contained substantial pre-existing uncommitted changes and the user did not request a commit. The RED/GREEN command outputs are preserved in the session and summarized here.

## Known gaps

- The local Docker daemon was unavailable, so `docker build --tag lfrs-api:compose-check .` could not run.
- Local Maven package attempts failed because the active host JDK cannot read Java 26 class files (`Unsupported major.minor version 70.0`). The Dockerfile uses Temurin 26, but its complete image build remains unverified until Docker is running.
- No GCP VM or public Quick Tunnel was contacted; deployment requires the operator's real inventory, immutable GHCR tags, and untracked production environment file.
- This infrastructure work does not resolve the application's existing authentication, authorization, password-hashing, rate-limiting, or production-seeding blockers. Do not share a public URL until those are remediated.
