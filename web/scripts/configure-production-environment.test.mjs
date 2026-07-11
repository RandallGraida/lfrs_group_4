import { describe, it } from 'node:test';
import assert from 'node:assert/strict';

import { buildProductionEnvironmentSource, normalizeApiBaseUrl } from './configure-production-environment.mjs';

describe('production API base URL configuration', () => {
  it('allows an empty API URL for same-origin relative pathing', () => {
    assert.equal(normalizeApiBaseUrl(''), '');
  });

  it('requires HTTPS for production', () => {
    assert.throws(() => normalizeApiBaseUrl('http://api.example.com'), /must use https/);
  });

  it('rejects localhost URLs', () => {
    assert.throws(() => normalizeApiBaseUrl('https://localhost:8080'), /must not point to localhost/);
  });

  it('rejects path-based API URLs', () => {
    assert.throws(() => normalizeApiBaseUrl('https://api.example.com/backend'), /must be an origin only/);
  });

  it('allows a same-origin API path for reverse-proxied deployments', () => {
    assert.equal(normalizeApiBaseUrl('/api/'), '/api');
  });

  it('rejects protocol-relative same-origin values', () => {
    assert.throws(() => normalizeApiBaseUrl('//api.example.com'), /must not be a protocol-relative URL/);
  });

  it('normalizes a valid API URL by removing the trailing slash', () => {
    assert.equal(normalizeApiBaseUrl('https://api.example.com/'), 'https://api.example.com');
  });

  it('generates a production Angular environment source file', () => {
    assert.equal(
      buildProductionEnvironmentSource('https://api.example.com'),
      [
        'export const environment = {',
        '  production: true,',
        "  apiBaseUrl: 'https://api.example.com',",
        '};',
        '',
      ].join('\n'),
    );
  });
});
