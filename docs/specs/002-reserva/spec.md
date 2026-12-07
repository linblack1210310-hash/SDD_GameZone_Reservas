# 002 - Crear reserva + anti-solape + correo confirmación

## Objetivo
Permitir reservar una sala validando solape y enviando correo de confirmación vía Worker + Resend.

## Historias
- Como jugador, quiero reservar una sala con fecha, horas, nombre y correo.
- Como administrador, quiero que el sistema impida solapes.
- Como jugador, quiero recibir correo de confirmación.

## Criterios de aceptación
- [ ] POST /api/reservas con datos válidos guarda CONFIRMADA en Neon y responde 201 con `id`, `salaId`, `salaNombre`, `jugadorNombre`, `jugadorEmail`, `fecha`, `horaInicio`, `horaFin`, `estado`, `notificacionEnviada` y `mensaje`.
- [x] Si el correo se envía, `notificacionEnviada` es `true` y `mensaje` confirma el envío.
- [x] Si falla el Worker o Resend, no se revierte la reserva: se responde 201 con `notificacionEnviada: false` y un mensaje claro de que la reserva quedó confirmada pero no se pudo enviar el correo.
- [x] Email inválido, fecha pasada u horaFin<=horaInicio → 400
- [x] Solape con reserva CONFIRMADA → 409 con mensaje claro
- [ ] Al crear, el Worker envía correo real vía Resend en < 10 s
- [x] Frontend muestra formulario y errores; no envía con email inválido
- [x] Pruebas automatizadas backend, frontend y worker pasan

## Contrato de creación
- Request: `salaId`, `jugadorNombre`, `jugadorEmail`, `fecha`, `horaInicio`, `horaFin`.
- Response 201: la reserva creada con los mismos nombres de campo definidos en `contracts/openapi.yaml`, además de `notificacionEnviada` (boolean) y `mensaje` (string).
- El resultado del correo no cambia el estado HTTP ni el estado CONFIRMADA de la reserva persistida.
- Response 400: datos de entrada inválidos. Response 409: cruce con una reserva CONFIRMADA.

## Fuera de alcance
- Editar reserva, pagos, login.