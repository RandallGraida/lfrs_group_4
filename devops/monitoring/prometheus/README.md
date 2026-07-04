# Prometheus

Prometheus is installed through kube-prometheus-stack after the LFRS API rollout is ready.

## Install

```bash
cd devops/ansible
ansible-playbook playbooks/deploy-monitoring.yml
```

The API chart exposes `/actuator/prometheus` and can create a `ServiceMonitor` with:

```yaml
metrics:
  enabled: true
  serviceMonitor:
    enabled: true
```

Apply `devops/monitoring/lfrs-api-rules.yaml` after kube-prometheus-stack is installed if alert rules are not bundled through GitOps.
