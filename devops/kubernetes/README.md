# Kubernetes

This folder is reserved for cluster-level Kubernetes notes and manifests that are not owned by a specific Helm chart.

Operational conventions:

- K3s uses the bundled Traefik ingress controller.
- The application namespace is `lfrs`.
- Monitoring is deployed to `monitoring` after the API rollout is ready.
- TLS is issued by cert-manager through the `letsencrypt-prod` ClusterIssuer.
- Generated kubeconfigs stay local under this folder and are ignored by Git.
- Application-specific secrets are created manually or supplied through untracked Helm values.

Application-specific backend resources should live in `devops/helm/lfrs-api` unless they are truly cluster-wide.
