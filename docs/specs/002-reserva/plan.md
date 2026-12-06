# Plan 002

## Backend
- Entidad Reserva (id, sala, jugadorNombre, jugadorEmail, fecha, horaInicio, horaFin, estado).
- ReservaRepository con query de cruce: estado=CONFIRMADA AND sala AND fecha AND (nuevaInicio < existenteFin) AND (nuevaFin > existenteInicio).
- DTOs con Bean Validation (@NotBlank, @Email, @FutureOrPresent, horaFin > horaInicio).
- ReservaService.crear() → ConflictoHorarioException (409).
- ReservaController POST /api/reservas (201/400/409).
- NotificacionClient (RestClient) → POST WORKER_URL/notify.

## Worker
- wrangler init TS, src/index.ts POST /notify.
- Llama Resend API con RESEND_API_KEY (secret).
- Rama CONFIRMACION envía HTML.

## Frontend
- reserva.service.ts (POST /api/reservas).
- ReservaFormComponent (sala, fecha, horas, nombre, email).

## Contratos
- worker-notify.json, openapi.yaml actualizado.

## Pruebas
- ReservaServiceTest (validaciones + solapes).
- ReservaControllerTest (201/400/409).
- NotificacionClientTest (MockRestServiceServer).
- reserva.service.spec.ts, reserva-form.component.spec.ts.
- worker index.test.ts (vitest, CONFIRMACION).