import { mkdirSync, writeFileSync } from 'node:fs';
import { dirname, resolve } from 'node:path';
import { fileURLToPath } from 'node:url';

const GENERATED_ENVIRONMENT_PATH = resolve(process.cwd(), 'src/environments/environment.generated.ts');

export function normalizeApiBaseUrl(rawValue) {
  const value = (rawValue ?? '').trim();
  if (!value) {
    return '';
  }

  if (value.startsWith('/')) {
    if (value.startsWith('//')) {
      throw new Error('LFRS_API_BASE_URL must not be a protocol-relative URL.');
    }

    return value.replace(/\/+$/, '') || '';
  }

  let url;
  try {
    url = new URL(value);
  } catch {
    throw new Error('LFRS_API_BASE_URL must be an absolute URL or same-origin path.');
  }

  if (url.protocol !== 'https:') {
    throw new Error('LFRS_API_BASE_URL must use https in production.');
  }

  const hostname = url.hostname.toLowerCase();
  if (hostname === 'localhost' || hostname === '127.0.0.1' || hostname === '0.0.0.0') {
    throw new Error('LFRS_API_BASE_URL must not point to localhost in production.');
  }

  if (url.pathname !== '/') {
    throw new Error('LFRS_API_BASE_URL must be an origin only, without a path.');
  }

  url.hash = '';
  url.search = '';
  return url.toString().replace(/\/$/, '');
}

export function buildProductionEnvironmentSource(apiBaseUrl) {
  return [
    'export const environment = {',
    '  production: true,',
    `  apiBaseUrl: '${apiBaseUrl}',`,
    '};',
    '',
  ].join('\n');
}

export function writeProductionEnvironment({ apiBaseUrl, outputPath = GENERATED_ENVIRONMENT_PATH }) {
  const normalizedApiBaseUrl = normalizeApiBaseUrl(apiBaseUrl);
  mkdirSync(dirname(outputPath), { recursive: true });
  writeFileSync(outputPath, buildProductionEnvironmentSource(normalizedApiBaseUrl));
  return outputPath;
}

function isMainModule() {
  return process.argv[1] === fileURLToPath(import.meta.url);
}

if (isMainModule()) {
  const outputPath = writeProductionEnvironment({
    apiBaseUrl: process.env.LFRS_API_BASE_URL,
  });
  console.log(`Generated ${outputPath}`);
}
