import assert from 'node:assert/strict';
import { readFile } from 'node:fs/promises';
import { afterEach, test } from 'node:test';
import proxy from '../api/index.mjs';

const originalBackendApiUrl = process.env.BACKEND_API_URL;
const originalFetch = globalThis.fetch;
const originalConsoleError = console.error;
const proxyPathParameter = '__vercel_proxy_path';

afterEach(() => {
  if (originalBackendApiUrl === undefined) {
    delete process.env.BACKEND_API_URL;
  } else {
    process.env.BACKEND_API_URL = originalBackendApiUrl;
  }
  globalThis.fetch = originalFetch;
  console.error = originalConsoleError;
});

function vercelRequest(path, { method = 'GET', headers, body, query = {} } = {}) {
  const params = new URLSearchParams({
    [proxyPathParameter]: path,
    ...query
  });
  return new Request(`https://frontend.example/api/index?${params}`, {
    method,
    headers,
    body
  });
}

test('proxies method, original query, JSON body and backend response', async () => {
  process.env.BACKEND_API_URL = 'https://reservas-backend.example/';
  let requestedUrl;
  let requestedOptions;
  globalThis.fetch = async (url, options) => {
    requestedUrl = url;
    requestedOptions = options;
    return new Response(JSON.stringify({ id: 12 }), {
      status: 201,
      headers: { 'content-type': 'application/json', 'x-result': 'created' }
    });
  };

  const request = vercelRequest('reservas', {
    method: 'POST',
    headers: { 'content-type': 'application/json' },
    body: JSON.stringify({ salaId: 2 }),
    query: { fecha: '2026-12-09' }
  });
  const response = await proxy.fetch(request);

  assert.equal(requestedUrl.href, 'https://reservas-backend.example/api/reservas?fecha=2026-12-09');
  assert.equal(requestedOptions.method, 'POST');
  assert.equal(requestedOptions.headers.get('content-type'), 'application/json');
  assert.equal(await new Response(requestedOptions.body).text(), '{"salaId":2}');
  assert.equal(response.status, 201);
  assert.equal(response.headers.get('content-type'), 'application/json');
  assert.equal(response.headers.get('x-result'), 'created');
  assert.equal(await response.text(), '{"id":12}');
});

test('returns a configuration error without calling the backend', async () => {
  delete process.env.BACKEND_API_URL;
  globalThis.fetch = async () => {
    assert.fail('fetch should not be called without BACKEND_API_URL');
  };

  const response = await proxy.fetch(vercelRequest('health'));
  assert.equal(response.status, 500);
  assert.match(await response.text(), /no está configurado/);
});

test('rejects invalid proxy paths without calling the backend', async () => {
  process.env.BACKEND_API_URL = 'https://reservas-backend.example';
  globalThis.fetch = async () => {
    assert.fail('fetch should not be called for an invalid proxy path');
  };

  const response = await proxy.fetch(vercelRequest('../../admin'));
  assert.equal(response.status, 400);
});

test('returns a gateway error when the backend cannot be reached', async () => {
  process.env.BACKEND_API_URL = 'https://reservas-backend.example';
  globalThis.fetch = async () => {
    throw new Error('connection refused');
  };
  console.error = () => {};

  const response = await proxy.fetch(vercelRequest('health'));
  assert.equal(response.status, 502);
  assert.match(await response.text(), /No se pudo conectar/);
});

test('Vercel config matches Angular output and routes API before the SPA fallback', async () => {
  const angular = JSON.parse(await readFile(new URL('../angular.json', import.meta.url), 'utf8'));
  const vercel = JSON.parse(await readFile(new URL('../vercel.json', import.meta.url), 'utf8'));
  const rewrites = vercel.rewrites;

  assert.equal(angular.projects.frontend.architect.build.options.outputPath, 'dist/frontend');
  assert.equal(vercel.outputDirectory, 'dist/frontend/browser');
  assert.deepEqual(rewrites[0], {
    source: '/api/:path*',
    destination: '/api/index?__vercel_proxy_path=:path*'
  });
  assert.deepEqual(rewrites[1], {
    source: '/:path((?!api/).*)',
    destination: '/index.html'
  });
});
