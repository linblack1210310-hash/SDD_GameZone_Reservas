# 003 - Listar + cancelar + correo cancelación

## Objetivo
Listar reservas con filtro por fecha, cancelar liberando horario y enviar correo de cancelación.

## Historias
- Como administrador, quiero ver reservas filtradas por fecha.
- Como jugador/admin, quiero cancelar una reserva y recibir aviso.

## Criterios de aceptación
- [ ] GET /api/reservas?fecha=YYYY-MM-DD → 200 con reservas del día ordenadas
- [ ] PATCH /api/reservas/{id}/cancelar → 200, estado CANCELADA en Neon
- [ ] Cancelar libera el horario para nuevas reservas
- [ ] Worker envía correo de cancelación vía Resend
- [ ] Cancelar id inexistente → 404
- [ ] Frontend muestra tabla con filtro y botón cancelar
- [ ] Pruebas pasan

## Fuera de alcance
- Editar, reembolsos, historial.