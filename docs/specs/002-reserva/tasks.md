# Tasks 002 - Crear reservas

- [x] T1: Aprobar el contrato de creación, actualizar `spec.md`, `plan.md` y `contracts/openapi.yaml` con la respuesta 201 y el manejo de fallo de notificación.
- [x] T2: Implementar la entidad `Reservation`, estado y relación con `Room`, siguiendo el modelo existente; probar mapeo y estado inicial (`ReservationTest` pasa).
- [x] T3: Implementar `ReservationRepository` con consulta de solape y bloqueo por sala durante la creación; `ReservationPersistenceServiceTest` cubre cruces exactos/parciales e intervalo contiguo.
- [x] T4: Implementar DTOs y validaciones de servidor (campos requeridos, email, fecha no pasada y horario válido); `ReservationRequestTest` pasa. La sala activa se valida en el servicio.
- [x] T5: Implementar `ReservationService` transaccional, persistencia, conflicto y comportamiento de fallo de notificación; `ReservationPersistenceServiceTest` y `ReservationServiceTest` pasan, incluyendo la reserva confirmada ante fallo del correo.
- [x] T6: Implementar cliente HTTP de notificaciones configurable y pruebas con servidor simulado: URL/payload correctos y error remoto propagado al servicio (`WorkerNotificationClientTest` pasa).
- [x] T7: Implementar `ReservationController` POST /api/reservas y pruebas MockMvc para 201/400/409 y cuerpo de respuesta aprobado (`ReservationControllerTest` pasa).
- [x] T8: Crear Worker TypeScript/Wrangler y endpoint POST /notify; `npm test` (7 tests), `npm run typecheck` y `npx wrangler deploy --dry-run` pasan. Usar solo las dependencias mínimas autorizadas.
- [x] T9: Completar `contracts/worker-notify.json` y alinear campos y formato de horas con backend/Worker; JSON válido y variables de despliegue documentadas.
- [x] T10: Implementar servicio Angular de reservas y pruebas HTTP de request/response/error (`ng test --watch=false` pasa).
- [x] T11: Implementar formulario standalone y pruebas de validación local, bloqueo de envío inválido, éxito y errores del servidor (`ng test --watch=false` pasa).
- [x] T12: Ejecutar todas las pruebas backend (26), frontend (11) y Worker (7), Worker typecheck y build Angular; todos pasan.
- [ ] T13: Smoke test real de Neon y correo pospuesto a la spec 004 por decisión del usuario; queda pendiente la validación con entorno Worker desplegado.
- [x] T14: Verificar `000-setup` y `origin`; commit `6b336ef` con el trabajo T1-T12 publicado en `origin/main`. T13 permanece pendiente hasta el despliegue de la spec 004, por decisión del usuario.
