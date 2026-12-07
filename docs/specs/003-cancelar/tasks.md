# Tasks 003 - Listar y cancelar reservas

- [x] T1: Precisar en `spec.md` la respuesta del listado/cancelación, cancelación repetida y fallo de correo; actualizar OpenAPI y el JSON Schema del Worker para GET/PATCH y `CANCELACION`; ambos contratos parsean correctamente.
- [x] T2: Implementar consultas en `ReservationRepository` para listar ordenado por fecha/hora/id y filtrar por fecha, más bloqueo de reserva al cancelar; verificar la invocación con pruebas backend.
- [x] T3: Implementar listado DTO y cancelación transaccional en `ReservationPersistenceService`; probar filtro, orden, id inexistente, transición a CANCELLED y estado que libera el horario.
- [x] T4: Implementar flujo de cancelación en `ReservationService` y ampliar `NotificationClient`; probar envío, repetición sin duplicar correo y fallo de notificación manteniendo CANCELLED.
- [x] T5: Implementar GET `/api/reservas` y PATCH `/api/reservas/{id}/cancelar` en controller; pruebas MockMvc de 200/400/404, filtro y forma de respuesta.
- [x] T6: Añadir al Worker la rama CANCELACION con plantilla HTML escapada; probar payload válido/inválido, correo, fallo y timeout de Resend, además de conservar CONFIRMACION.
- [x] T7: Extender `ReservationService` Angular con GET opcional por fecha y PATCH; pruebas de URL, query, payload y respuestas.
- [x] T8: Crear e integrar `ReservationsListComponent`; probar filtro, tabla, estado, acción solo para CONFIRMADA, respuesta de cancelación y errores.
- [x] T9: Ejecutar todas las pruebas backend, frontend y Worker; ejecutar frontend build, Worker typecheck y Wrangler dry-run; validar contratos y criterios locales. No ejecutar correo/Worker real; queda para la spec 004.
- [x] T10: Verificar estado de `000-setup` y remote `origin`; ejecutar `git add .`, crear commit descriptivo con trailer Co-authored-by y hacer `git push origin main`.
