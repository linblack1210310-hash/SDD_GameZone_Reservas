const assert = require('node:assert/strict');
const { afterEach, test } = require('node:test');
const handler = require('../api/[...path].js');

const originalBackendApiUrl = process.env.BACKEND_API_URL;
const originalFetch = global.fetch;
const originalConsoleError = console.error;

afterEach(() => {
  if (originalBackendApiUrl === undefined) {
    delete process.env.BACKEND_API_URL;
  } else {
    process.env.BACKEND_API_URL = originalBackendApiUrl;
  }
  global.fetch = originalFetch;
  console.error = originalConsoleError;
});

function createResponse() {
  return {
    headers: {},
    statusCode: undefined,
    body: undefined,
    setHeader(name, value) {
      this.headers[name.toLowerCase()] = value;
    },
    end(body) {
      this.body = body;
    }
  };
}

test('proxies method, query, JSON body and backend response', async () => {
  process.env.BACKEND_API_URL = 'https://reservas-backend.example/';
  let requestedUrl;
  let requestedOptions;
  global.fetch = async (url, options) => {
    requestedUrl = url;
    requestedOptions = options;
    return new Response(JSON.stringify({ id: 12 }), {
      status: 201,
      headers: { 'content-type': 'application/json', 'x-result': 'created' }
    });
  };

  const response = createResponse();
  await handler({
    method: 'POST',
    url: '/api/reservas?fecha=2026-12-09',
    headers: { 'content-type': 'application/json', host: 'vercel.example' },
    body: { salaId: 2 }
  }, response);

  assert.equal(requestedUrl.href, 'https://reservas-backend.example/api/reservas?fecha=2026-12-09');
  assert.equal(requestedOptions.method, 'POST');
  assert.equal(requestedOptions.headers.get('content-type'), 'application/json');
  assert.equal(requestedOptions.headers.has('host'), false);
  assert.equal(requestedOptions.body, '{"salaId":2}');
  assert.equal(response.statusCode, 201);
  assert.equal(response.headers['content-type'], 'application/json');
  assert.equal(response.headers['x-result'], 'created');
  assert.equal(response.body.toString(), '{"id":12}');
});

test('returns a configuration error without calling the backend', async () => {
  delete process.env.BACKEND_API_URL;
  global.fetch = async () => {
    assert.fail('fetch should not be called without BACKEND_API_URL');
  };

  const response = createResponse();
  await handler({ method: 'GET', url: '/api/health', headers: {} }, response);

  assert.equal(response.statusCode, 500);
  assert.match(response.body, /no está configurado/);
});

test('rejects absolute request targets outside the backend API path', async () => {
  process.env.BACKEND_API_URL = 'https://reservas-backend.example';
  global.fetch = async () => {
    assert.fail('fetch should not be called for an absolute external URL');
  };

  const response = createResponse();
  await handler({
    method: 'GET',
    url: 'https://untrusted.example/api/health',
    headers: {}
  }, response);

  assert.equal(response.statusCode, 400);
});

test('returns a gateway error when the backend cannot be reached', async () => {
  process.env.BACKEND_API_URL = 'https://reservas-backend.example';
  global.fetch = async () => {
    throw new Error('connection refused');
  };
  console.error = () => {};

  const response = createResponse();
  await handler({ method: 'GET', url: '/api/health', headers: {} }, response);

  assert.equal(response.statusCode, 502);
  assert.match(response.body, /No se pudo conectar/);
});
