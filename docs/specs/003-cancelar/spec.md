# 003 - Listar + cancelar + correo de cancelación

## Objetivo
Listar reservas con filtro opcional por fecha, cancelar liberando horario y enviar correo de cancelación.

## Historias
- Como administrador, quiero ver reservas filtradas por fecha.
- Como jugador/admin, quiero cancelar una reserva y recibir aviso.

## Criterios de aceptación
- [ ] GET /api/reservas sin filtro devuelve todas las reservas; con `fecha=YYYY-MM-DD` devuelve solo las de ese día, ordenadas por fecha, hora de inicio e id ascendente.
- [ ] PATCH /api/reservas/{id}/cancelar cambia una reserva CONFIRMADA a CANCELADA en Neon y responde 200 con los datos de reserva, `notificacionEnviada` y `mensaje`.
- [ ] Una reserva CANCELADA no causa conflicto con nuevas reservas para el mismo horario.
- [ ] Cancelar una reserva ya CANCELADA es idempotente: 200, estado CANCELADA y no se envía un segundo correo.
- [ ] La rama CANCELACION del Worker solicita el correo de cancelación a Resend; su prueba cloud/real se ejecutará en la spec 004.
- [ ] Si falla el Worker o Resend después de guardar la cancelación, no se revierte el estado: se responde 200 con `notificacionEnviada: false` y un mensaje claro.
- [ ] Fecha de filtro inválida → 400; id inexistente al cancelar → 404.
- [ ] Frontend muestra tabla con filtro, estado, errores y botón cancelar solo para reservas CONFIRMADA.
- [ ] Pruebas unitarias/backend, frontend y Worker pasan.

## Contrato de cancelación
- GET devuelve el esquema `Reserva` de `contracts/openapi.yaml`, sin campos de notificación.
- PATCH 200 devuelve los campos de la reserva (`id`, `salaId`, `salaNombre`, `jugadorNombre`, `jugadorEmail`, `fecha`, `horaInicio`, `horaFin`, `estado`) y `notificacionEnviada`/`mensaje`.
- Para repetición idempotente, `notificacionEnviada` es `false` y el mensaje indica que la reserva ya estaba cancelada y no se reenvió el correo.
- La transición CANCELADA se confirma antes de notificar. Un fallo de correo no revierte la cancelación.
- El payload al Worker usa `tipo: "CANCELACION"` y los campos establecidos en `contracts/worker-notify.json`.
- No se enviará correo real en esta spec; el despliegue y smoke test de Resend corresponden a la spec 004.

## Fuera de alcance
- Editar, reembolsos, historial.