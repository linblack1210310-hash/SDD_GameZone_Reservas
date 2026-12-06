# 002 - Crear reserva + anti-solape + correo confirmación

## Objetivo
Permitir reservar una sala validando solape y enviando correo de confirmación vía Worker + Resend.

## Historias
- Como jugador, quiero reservar una sala con fecha, horas, nombre y correo.
- Como administrador, quiero que el sistema impida solapes.
- Como jugador, quiero recibir correo de confirmación.

## Criterios de aceptación
- [ ] POST /api/reservas con datos válidos → 201 y guarda CONFIRMADA en Neon
- [ ] Email inválido, fecha pasada u horaFin<=horaInicio → 400
- [ ] Solape con reserva CONFIRMADA → 409 con mensaje claro
- [ ] Al crear, el Worker envía correo real vía Resend en < 10 s
- [ ] Frontend muestra formulario y errores; no envía con email inválido
- [ ] Pruebas backend, frontend y worker pasan

## Fuera de alcance
- Editar reserva, pagos, login.