const proxyPathParameter = '__vercel_proxy_path';

const hopByHopHeaders = new Set([
  'connection',
  'content-encoding',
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

function getTargetUrl(requestUrl, backendOrigin) {
  const incomingUrl = new URL(requestUrl);
  const proxyPath = incomingUrl.searchParams.get(proxyPathParameter);
  if (!proxyPath || proxyPath.startsWith('/')) {
    return null;
  }

  const targetUrl = new URL(`/api/${proxyPath}`, backendOrigin);
  if (!targetUrl.pathname.startsWith('/api/')) {
    return null;
  }

  const query = new URLSearchParams(incomingUrl.searchParams);
  query.delete(proxyPathParameter);
  targetUrl.search = query.toString();
  return targetUrl;
}

function filterHeaders(headers) {
  const filteredHeaders = new Headers(headers);
  const connectionHeader = filteredHeaders.get('connection');
  if (connectionHeader) {
    for (const headerName of connectionHeader.split(',')) {
      filteredHeaders.delete(headerName.trim());
    }
  }
  for (const headerName of hopByHopHeaders) {
    filteredHeaders.delete(headerName);
  }
  return filteredHeaders;
}

export default {
  async fetch(request) {
    const backendOrigin = getBackendOrigin(process.env.BACKEND_API_URL);
    if (!backendOrigin) {
      return Response.json(
        { mensaje: 'El proxy API no está configurado correctamente.' },
        { status: 500 }
      );
    }

    const targetUrl = getTargetUrl(request.url, backendOrigin);
    if (!targetUrl) {
      return Response.json(
        { mensaje: 'La ruta solicitada no es válida.' },
        { status: 400 }
      );
    }

    const method = request.method.toUpperCase();
    const body = ['GET', 'HEAD'].includes(method) ? undefined : await request.arrayBuffer();

    let backendResponse;
    try {
      backendResponse = await fetch(targetUrl, {
        method,
        headers: filterHeaders(request.headers),
        body
      });
      const responseBody = await backendResponse.arrayBuffer();
      return new Response(responseBody.byteLength === 0 ? null : responseBody, {
        status: backendResponse.status,
        statusText: backendResponse.statusText,
        headers: filterHeaders(backendResponse.headers)
      });
    } catch (error) {
      console.error('No se pudo conectar con el backend desde el proxy de Vercel.', error);
      return Response.json(
        { mensaje: 'No se pudo conectar con el backend.' },
        { status: 502 }
      );
    }
  }
};
