# Grafana

Grafana OSS is installed with kube-prometheus-stack and remains private by default.

## Access

```bash
KUBECONFIG=devops/kubernetes/kubeconfig-lfrs \
  kubectl -n monitoring port-forward svc/kube-prometheus-stack-grafana 3000:80
```

Open `http://localhost:3000` and use the admin password from the untracked monitoring values file. Do not expose Grafana publicly unless it has explicit authentication and TLS configuration.

Use the default kube-prometheus-stack Kubernetes dashboards plus JVM/Spring Boot dashboards backed by the LFRS API `ServiceMonitor`.
