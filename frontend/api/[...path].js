const requestHopByHopHeaders = new Set([
  'connection',
  'content-length',
  'expect',
  'host',
  'keep-alive',
  'proxy-authenticate',
  'proxy-authorization',
  'te',
  'trailer',
  'transfer-encoding',
  'upgrade'
]);

const responseHopByHopHeaders = new Set([
  ...requestHopByHopHeaders,
  'content-encoding'
]);

function getBackendOrigin(value) {
  if (!value) {
    return null;
  }

  try {
    const url = new URL(value);
    if (
      !['http:', 'https:'].includes(url.protocol) ||
      url.username ||
      url.password ||
      url.pathname !== '/' ||
      url.search ||
      url.hash
    ) {
      return null;
    }

    return url.origin;
  } catch {
    return null;
  }
}

function createRequestHeaders(headers) {
  const forwardedHeaders = new Headers();
  for (const [name, value] of Object.entries(headers)) {
    if (value === undefined || requestHopByHopHeaders.has(name.toLowerCase())) {
      continue;
    }
    forwardedHeaders.set(name, Array.isArray(value) ? value.join(', ') : value);
  }
  return forwardedHeaders;
}

function getRequestBody(body) {
  if (body === undefined || body === null) {
    return undefined;
  }
  if (typeof body === 'string' || Buffer.isBuffer(body)) {
    return body;
  }
  return JSON.stringify(body);
}

async function handler(request, response) {
  const backendOrigin = getBackendOrigin(process.env.BACKEND_API_URL);
  if (!backendOrigin) {
    response.statusCode = 500;
    response.setHeader('content-type', 'application/json; charset=utf-8');
    response.end(JSON.stringify({ mensaje: 'El proxy API no está configurado correctamente.' }));
    return;
  }

  const method = request.method || 'GET';
  let targetUrl;
  try {
    targetUrl = new URL(request.url || '/', backendOrigin);
  } catch {
    response.statusCode = 400;
    response.setHeader('content-type', 'application/json; charset=utf-8');
    response.end(JSON.stringify({ mensaje: 'La ruta solicitada no es válida.' }));
    return;
  }
  if (targetUrl.origin !== backendOrigin || !targetUrl.pathname.startsWith('/api/')) {
    response.statusCode = 400;
    response.setHeader('content-type', 'application/json; charset=utf-8');
    response.end(JSON.stringify({ mensaje: 'La ruta solicitada no es válida.' }));
    return;
  }

  const requestBody = ['GET', 'HEAD'].includes(method) ? undefined : getRequestBody(request.body);

  let backendResponse;
  try {
    backendResponse = await fetch(targetUrl, {
      method,
      headers: createRequestHeaders(request.headers || {}),
      body: requestBody
    });
  } catch (error) {
    console.error('No se pudo conectar con el backend desde el proxy de Vercel.', error);
    response.statusCode = 502;
    response.setHeader('content-type', 'application/json; charset=utf-8');
    response.end(JSON.stringify({ mensaje: 'No se pudo conectar con el backend.' }));
    return;
  }

  response.statusCode = backendResponse.status;
  for (const [name, value] of backendResponse.headers) {
    if (!responseHopByHopHeaders.has(name.toLowerCase())) {
      response.setHeader(name, value);
    }
  }
  response.end(Buffer.from(await backendResponse.arrayBuffer()));
}

module.exports = handler;
