# Arquitectura — GameZone Reservas

## Carpetas
- /backend: Spring Boot, API REST bajo /api, puerto 8080
- /frontend: Angular 22 standalone, puerto 4200
- /worker-notificaciones: Cloudflare Worker TS, endpoint POST /notify
- /contracts: openapi.yaml + worker-notify.json (contratos compartidos)
- /docs/specs: una carpeta por cambio (000 a 004)

## Flujo de una reserva
1. Angular (Vercel) envía POST /api/reservas a Spring Boot (Render).
2. Spring Boot valida datos y consulta Neon para detectar solape.
3. Si no hay solape: guarda reserva CONFIRMADA en Neon.
4. Spring Boot llama al Worker (Cloudflare) con payload de confirmación.
5. Worker llama a Resend API y envía correo HTML al jugador.
6. Worker responde 201 a Spring Boot; Spring Boot responde 201 a Angular.

## Flujo de cancelación
1. Angular envía PATCH /api/reservas/{id}/cancelar.
2. Spring Boot cambia estado a CANCELADA en Neon (libera horario).
3. Spring Boot llama al Worker con tipo=CANCELACION.
4. Worker envía correo de cancelación vía Resend.

## Puertos y URLs
- Backend local: http://localhost:8080
- Frontend local: http://localhost:4200
- Worker local: http://localhost:8787 (wrangler dev)
- Producción: URLs las asigna Render/Vercel/Cloudflare al desplegar

## CORS
- Spring Boot acepta origen del frontend (env `FRONTEND_ORIGIN`, en producción el dominio Vercel).

## Variables de entorno (backend)
- DATABASE_URL (Neon)
- WORKER_URL (Cloudflare Worker)
- FRONTEND_ORIGIN (dominio Vercel)
- RESEND_FROM (remitente)

## Variables de entorno (worker)
- RESEND_API_KEY (secret de wrangler)
- RESEND_FROM