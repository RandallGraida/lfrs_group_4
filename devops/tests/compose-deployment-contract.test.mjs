import assert from 'node:assert/strict';
import { readFile } from 'node:fs/promises';
import { describe, test } from 'node:test';

const read = (path) => readFile(new URL(path, import.meta.url), 'utf8');

describe('single-VM Compose deployment contract', () => {
  test('keeps the API private, exposes only the web origin, and makes monitoring optional', async () => {
    const compose = await read('../compose/environments/prod/compose.yaml');
    const apiDockerfile = await read('../../Dockerfile');
    const nginx = await read('../../web/nginx.conf');

    assert.match(compose, /^  api:/m);
    assert.match(compose, /^  web:/m);
    assert.match(compose, /^  prometheus:/m);
    assert.match(compose, /^  grafana:/m);
    assert.match(compose, /127\.0\.0\.1:\$\{LFRS_WEB_PORT:-8080\}:8080/);
    assert.match(compose, /profiles:\s*\n\s*- monitoring/m);
    const api = compose.match(/^  api:\n([\s\S]*?)(?=^  [a-z][^:]*:|\Z)/m)?.[1];
    assert.ok(api, 'the API service must have a bounded Compose section');
    assert.doesNotMatch(api, /^    ports:/m);
    assert.doesNotMatch(compose, /cloudflared:/);
    assert.match(nginx, /proxy_pass http:\/\/api:8080;/);
    assert.match(compose, /condition: service_healthy/);
    assert.match(apiDockerfile, /HEALTHCHECK[\s\S]*\/actuator\/health\/readiness/);
  });

  test('uses Ansible to install Docker and a Quick Tunnel without K3s or Helm', async () => {
    const bootstrap = await read('../ansible/playbooks/bootstrap-compose.yml');
    const deploy = await read('../ansible/playbooks/deploy-compose.yml');
    const variables = await read('../ansible/group_vars/all.yml');

    assert.match(bootstrap, /docker\.io/);
    assert.match(bootstrap, /docker-compose-v2/);
    assert.match(bootstrap, /tunnel --no-autoupdate --protocol http2 --url \{\{ lfrs_web_origin_url \}\}/);
    assert.doesNotMatch(bootstrap, /\bk3s\b/i);
    assert.doesNotMatch(bootstrap, /\bhelm\b/i);
    assert.match(deploy, /- docker\n\s*- compose/);
    assert.doesNotMatch(deploy, /\bkubectl\b/i);
    assert.doesNotMatch(deploy, /\bhelm\b/i);
    assert.match(variables, /cloudflared_version: "[0-9.]+"/);
    assert.match(variables, /cloudflared_deb_checksum: sha256:[a-f0-9]{64}/);
    assert.doesNotMatch(variables, /releases\/latest/);
  });

  test('does not retain a Kubernetes API firewall or control-plane output', async () => {
    const terraform = await read('../terraform/modules/gcp_vm/main.tf');
    const outputs = await read('../terraform/environments/prod/outputs.tf');

    assert.doesNotMatch(terraform, /k3s_api/);
    assert.doesNotMatch(outputs, /kubectl_tunnel_command/);
    assert.doesNotMatch(outputs, /kubernetes_api_endpoint/);
  });
});
