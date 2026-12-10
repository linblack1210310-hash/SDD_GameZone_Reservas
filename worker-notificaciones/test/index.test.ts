import { readFileSync } from 'node:fs';
import { afterEach, describe, expect, it, vi } from 'vitest';
import { handleRequest, type Env } from '../src/index';

interface NotificationPayload {
  tipo: 'CONFIRMACION' | 'CANCELACION';
  to: string;
  jugadorNombre: string;
  salaNombre: string;
  fecha: string;
  horaInicio: string;
  horaFin: string;
}

const contract = JSON.parse(
  readFileSync(new URL('../../contracts/worker-notify.json', import.meta.url), 'utf8')
) as { examples: [NotificationPayload, NotificationPayload] };
const [payload, cancellationPayload] = contract.examples;

const wranglerConfig = JSON.parse(
  readFileSync(new URL('../wrangler.jsonc', import.meta.url), 'utf8')
) as { vars: { RESEND_API_URL: string; RESEND_FROM: string } };

const configuredEnv: Env = {
  RESEND_API_KEY: 'test-key',
  ...wranglerConfig.vars
};

const request = (body: unknown, path = '/notify', method = 'POST'): Request =>
  new Request(`https://worker.test${path}`, {
    method,
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(body)
  });

afterEach(() => {
  vi.unstubAllGlobals();
});

describe('notification Worker', () => {
  it('defines the Resend endpoint and sender as non-secret Wrangler variables', () => {
    const config = JSON.parse(
      readFileSync(new URL('../wrangler.jsonc', import.meta.url), 'utf8')
    ) as { vars?: Record<string, string> };

    expect(config.vars).toMatchObject({
      RESEND_API_URL: 'https://api.resend.com/emails',
      RESEND_FROM: 'onboarding@resend.dev'
    });
    expect(config.vars).not.toHaveProperty('RESEND_API_KEY');
  });

  it('sends a confirmation through the configured Resend endpoint', async () => {
    const fetchMock = vi.fn().mockResolvedValue(Response.json({ id: 'test-message-id' }));
    vi.stubGlobal('fetch', fetchMock);

    const response = await handleRequest(request(payload), configuredEnv);
    const body = await response.json() as { enviado: boolean; mensaje: string };

    expect(response.status).toBe(200);
    expect(body.enviado).toBe(true);
    expect(body.mensaje).toContain('aceptado por Resend');
    expect(fetchMock).toHaveBeenCalledWith(
      configuredEnv.RESEND_API_URL,
      expect.objectContaining({
        method: 'POST',
        headers: {
          Authorization: 'Bearer test-key',
          'Content-Type': 'application/json'
        }
      })
    );
    const resendBody = JSON.parse(fetchMock.mock.calls[0][1].body as string) as {
      from: string;
      to: string[];
      html: string;
    };
    expect(resendBody.from).toBe('onboarding@resend.dev');
    expect(resendBody.to).toEqual(['jugador@example.com']);
    expect(resendBody.html).toContain('Juan');
  });

  it('does not confirm success when Resend omits its message id', async () => {
    const fetchMock = vi.fn().mockResolvedValue(Response.json({ message: 'unexpected response' }));
    vi.stubGlobal('fetch', fetchMock);

    const response = await handleRequest(request(payload), configuredEnv);
    const body = await response.json() as { enviado?: boolean };

    expect(response.status).toBe(502);
    expect(body.enviado).toBeUndefined();
  });

  it('escapes user-provided HTML in the confirmation email', async () => {
    const fetchMock = vi.fn().mockResolvedValue(Response.json({ id: 'test-message-id' }));
    vi.stubGlobal('fetch', fetchMock);

    await handleRequest(request({ ...payload, jugadorNombre: '<script>alert(1)</script>' }), configuredEnv);

    const resendBody = JSON.parse(fetchMock.mock.calls[0][1].body as string) as { html: string };
    expect(resendBody.html).not.toContain('<script>');
    expect(resendBody.html).toContain('&lt;script&gt;');
  });

  it('sends a cancellation email with escaped user-provided HTML', async () => {
    const fetchMock = vi.fn().mockResolvedValue(Response.json({ id: 'test-message-id' }));
    vi.stubGlobal('fetch', fetchMock);

    const response = await handleRequest(
      request({ ...cancellationPayload, salaNombre: '<b>PS5</b>' }),
      configuredEnv
    );
    const body = await response.json() as { enviado: boolean; mensaje: string };
    const resendBody = JSON.parse(fetchMock.mock.calls[0][1].body as string) as {
      subject: string;
      html: string;
    };

    expect(response.status).toBe(200);
    expect(body.enviado).toBe(true);
    expect(body.mensaje).toBe('Correo de cancelación aceptado por Resend.');
    expect(resendBody.subject).toBe('Cancelación de reserva GameZone');
    expect(resendBody.html).toContain('fue cancelada');
    expect(resendBody.html).toContain('&lt;b&gt;PS5&lt;/b&gt;');
  });

  it('rejects invalid payload without calling Resend', async () => {
    const fetchMock = vi.fn();
    vi.stubGlobal('fetch', fetchMock);

    const response = await handleRequest(request({ ...payload, tipo: 'NO_VALIDO' }), configuredEnv);

    expect(response.status).toBe(400);
    expect(fetchMock).not.toHaveBeenCalled();
  });

  it('rejects undeclared fields from outside the notification contract', async () => {
    const fetchMock = vi.fn();
    vi.stubGlobal('fetch', fetchMock);

    const response = await handleRequest(request({ ...payload, reservationId: 10 }), configuredEnv);

    expect(response.status).toBe(400);
    expect(fetchMock).not.toHaveBeenCalled();
  });

  it('returns an explicit error when Resend configuration is missing', async () => {
    const fetchMock = vi.fn();
    vi.stubGlobal('fetch', fetchMock);

    const response = await handleRequest(request(payload), { RESEND_API_KEY: 'test-key' });

    expect(response.status).toBe(500);
    expect(fetchMock).not.toHaveBeenCalled();
  });

  it('reports Resend errors to the backend', async () => {
    const fetchMock = vi.fn().mockResolvedValue(new Response('upstream error', { status: 500 }));
    vi.stubGlobal('fetch', fetchMock);

    const response = await handleRequest(request(payload), configuredEnv);

    expect(response.status).toBe(502);
  });

  it('times out Resend requests before the backend response deadline', async () => {
    const fetchMock = vi.fn().mockRejectedValue(new DOMException('Request timed out', 'TimeoutError'));
    vi.stubGlobal('fetch', fetchMock);

    const response = await handleRequest(request(payload), configuredEnv);

    expect(response.status).toBe(502);
    expect(fetchMock.mock.calls[0][1].signal).toBeInstanceOf(AbortSignal);
  });

  it('reports Resend errors for cancellation requests', async () => {
    const fetchMock = vi.fn().mockResolvedValue(new Response('upstream error', { status: 500 }));
    vi.stubGlobal('fetch', fetchMock);

    const response = await handleRequest(request(cancellationPayload), configuredEnv);
    const body = await response.json() as { mensaje: string };

    expect(response.status).toBe(502);
    expect(body.mensaje).toBe('Resend no pudo enviar el correo de cancelación.');
  });

  it('times out Resend cancellation requests', async () => {
    const fetchMock = vi.fn().mockRejectedValue(new DOMException('Request aborted', 'AbortError'));
    vi.stubGlobal('fetch', fetchMock);

    const response = await handleRequest(request(cancellationPayload), configuredEnv);

    expect(response.status).toBe(502);
    expect(fetchMock.mock.calls[0][1].signal).toBeInstanceOf(AbortSignal);
  });

  it('returns 404 for paths other than notify', async () => {
    const response = await handleRequest(request(payload, '/unknown'), configuredEnv);

    expect(response.status).toBe(404);
  });
});
