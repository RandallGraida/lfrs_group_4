import { describe, it } from 'node:test';
import assert from 'node:assert/strict';

import { buildProductionEnvironmentSource, normalizeApiBaseUrl } from './configure-production-environment.mjs';

describe('production API base URL configuration', () => {
  it('requires an API URL', () => {
    assert.throws(() => normalizeApiBaseUrl(''), /LFRS_API_BASE_URL is required/);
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
