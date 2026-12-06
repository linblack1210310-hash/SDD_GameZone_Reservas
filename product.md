# Producto — GameZone Reservas

## Problema
El dueño de GameZone (centro gamer con 5 salas: VR, PC Gamer, PS5, Xbox Series X, Nintendo Switch 2) gestiona reservas manualmente (cuaderno, WhatsApp, memoria). Esto provoca doble reserva, horas muertas y clientes sin comprobante formal.

## Usuario
- Jugador/Visitante: reserva una sala sin login.
- Administrador: consulta agenda y cancela reservas.

## Dentro del alcance (MVP)
- Catálogo de las 5 salas con capacidad y tarifa/hora.
- Crear reserva con fecha, hora inicio, hora fin, nombre y correo.
- Bloqueo de cruce de horarios (HTTP 409).
- Correo de confirmación vía Cloudflare Worker + Resend.
- Listado de reservas con filtro por fecha.
- Cancelar reserva y correo de cancelación.
- Validaciones: email, fecha no pasada, horaFin > horaInicio.
- Despliegue 100% por CLI: Render (backend), Vercel (frontend), Wrangler (worker), Neon (PostgreSQL).

## Fuera del alcance (recorte documentado por tiempo: 2 días)
- Login/autenticación de usuarios y roles.
- Edición de reserva (solo crear y cancelar).
- Pago en línea.
- Múltiples administradores.
- Notificaciones push o SMS (solo correo).
- Panel de métricas o reportes.
- OpenAPI escrito a mano (se genera con springdoc si alcanza el tiempo).
- Estética gaming avanzada (se usa CSS/Tailwind básico).

## Criterios de éxito
- Un jugador completa una reserva real en < 30 s desde el frontend desplegado.
- El correo de confirmación llega en < 10 s.
- No existen dos reservas CONFIRMADAS solapadas en la misma sala.
- Las 3 URLs (frontend, backend, worker) responden por HTTPS.