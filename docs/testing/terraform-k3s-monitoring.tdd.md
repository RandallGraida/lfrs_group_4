# Terraform K3s Monitoring TDD Evidence

## Source Plan

Derived from the implementation request for Oracle Terraform provisioning, K3s bootstrap, Helm deployment, and delayed Prometheus/Grafana monitoring.

## User Journeys

- As a platform operator, I want Terraform to provision an Oracle Always Free VM and network, so the backend has repeatable free-tier compute.
- As a platform operator, I want Ansible to bootstrap K3s and deploy the Helm release, so the cluster can be rebuilt without manual drift.
- As an operator, I want Prometheus/Grafana installed after the API is ready, so dashboards scrape real actuator metrics.

## Task Report

- RED/static baseline: `terraform -chdir=devops/terraform/oracle validate` passed on the previous empty placeholder directory, proving Terraform had no real infrastructure contract yet.
- Terraform implementation: added OCI provider config, network, NSG, ARM VM, variables, outputs, and example tfvars.
- K3s bootstrap: added Ansible inventory example, host bootstrap, cert-manager/API deploy, and monitoring deploy playbooks.
- Monitoring: added Prometheus actuator registry dependency, production `/actuator/prometheus` exposure, ServiceMonitor support, kube-prometheus-stack values, and alert rules.
- GREEN validation commands should include `terraform fmt -check`, `terraform validate`, `helm lint`, `helm template`, Ansible syntax check, and Maven tests. Local availability determines which commands can run in this session.
