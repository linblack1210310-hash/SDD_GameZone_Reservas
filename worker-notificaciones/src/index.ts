export interface Env {
  RESEND_API_KEY?: string;
  RESEND_API_URL?: string;
  RESEND_FROM?: string;
}

interface ConfirmationNotification {
  tipo: 'CONFIRMACION';
  to: string;
  jugadorNombre: string;
  salaNombre: string;
  fecha: string;
  horaInicio: string;
  horaFin: string;
}

interface ResendMessage {
  from: string;
  to: string[];
  subject: string;
  html: string;
}

const RESEND_TIMEOUT_MS = 8000;

const jsonResponse = (status: number, body: Record<string, unknown>): Response =>
  Response.json(body, { status });

const isEmail = (value: string): boolean =>
  /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(value);

const isValidDate = (value: string): boolean => {
  if (!/^\d{4}-\d{2}-\d{2}$/.test(value)) {
    return false;
  }

  const date = new Date(`${value}T00:00:00Z`);
  return !Number.isNaN(date.valueOf()) && date.toISOString().slice(0, 10) === value;
};

const isValidTime = (value: string): boolean =>
  /^(?:[01]\d|2[0-3]):[0-5]\d$/.test(value);

const parseNotification = (value: unknown): ConfirmationNotification | null => {
  if (typeof value !== 'object' || value === null) {
    return null;
  }

  const candidate = value as Record<string, unknown>;
  if (
    candidate.tipo !== 'CONFIRMACION' ||
    typeof candidate.to !== 'string' ||
    !isEmail(candidate.to) ||
    typeof candidate.jugadorNombre !== 'string' ||
    candidate.jugadorNombre.trim().length === 0 ||
    typeof candidate.salaNombre !== 'string' ||
    candidate.salaNombre.trim().length === 0 ||
    typeof candidate.fecha !== 'string' ||
    !isValidDate(candidate.fecha) ||
    typeof candidate.horaInicio !== 'string' ||
    !isValidTime(candidate.horaInicio) ||
    typeof candidate.horaFin !== 'string' ||
    !isValidTime(candidate.horaFin) ||
    candidate.horaFin <= candidate.horaInicio
  ) {
    return null;
  }

  return {
    tipo: 'CONFIRMACION',
    to: candidate.to,
    jugadorNombre: candidate.jugadorNombre,
    salaNombre: candidate.salaNombre,
    fecha: candidate.fecha,
    horaInicio: candidate.horaInicio,
    horaFin: candidate.horaFin
  };
};

const escapeHtml = (value: string): string =>
  value.replace(/[&<>"']/g, (character) => {
    switch (character) {
      case '&': return '&amp;';
      case '<': return '&lt;';
      case '>': return '&gt;';
      case '"': return '&quot;';
      case "'": return '&#39;';
      default: return character;
    }
  });

const createEmail = (notification: ConfirmationNotification, from: string): ResendMessage => ({
  from,
  to: [notification.to],
  subject: 'Confirmación de reserva GameZone',
  html: `<p>Hola ${escapeHtml(notification.jugadorNombre)},</p>
    <p>Tu reserva en ${escapeHtml(notification.salaNombre)} está confirmada.</p>
    <p>Fecha: ${escapeHtml(notification.fecha)}<br>
    Horario: ${escapeHtml(notification.horaInicio)} - ${escapeHtml(notification.horaFin)}</p>`
});

export async function handleRequest(request: Request, env: Env): Promise<Response> {
  const url = new URL(request.url);
  if (url.pathname !== '/notify') {
    return jsonResponse(404, { mensaje: 'Ruta no encontrada.' });
  }
  if (request.method !== 'POST') {
    return jsonResponse(405, { mensaje: 'Método no permitido.' });
  }

  let body: unknown;
  try {
    body = await request.json();
  } catch (error) {
    if (error instanceof SyntaxError || error instanceof TypeError) {
      return jsonResponse(400, { mensaje: 'El cuerpo JSON no es válido.' });
    }
    throw error;
  }

  const notification = parseNotification(body);
  if (!notification) {
    return jsonResponse(400, { mensaje: 'El payload de confirmación no es válido.' });
  }

  if (!env.RESEND_API_KEY || !env.RESEND_API_URL || !env.RESEND_FROM) {
    return jsonResponse(500, { mensaje: 'La configuración de Resend está incompleta.' });
  }

  let resendResponse: Response;
  try {
    resendResponse = await fetch(env.RESEND_API_URL, {
      method: 'POST',
      headers: {
        Authorization: `Bearer ${env.RESEND_API_KEY}`,
        'Content-Type': 'application/json'
      },
      body: JSON.stringify(createEmail(notification, env.RESEND_FROM)),
      signal: AbortSignal.timeout(RESEND_TIMEOUT_MS)
    });
  } catch (error) {
    if (error instanceof TypeError || (error instanceof DOMException && error.name === 'AbortError')) {
      return jsonResponse(502, { mensaje: 'No se pudo conectar con el servicio de correo.' });
    }
    throw error;
  }

  if (!resendResponse.ok) {
    return jsonResponse(502, { mensaje: 'Resend no pudo enviar el correo de confirmación.' });
  }

  return jsonResponse(200, { mensaje: 'Correo de confirmación enviado.' });
}

export default {
  fetch: handleRequest
};
