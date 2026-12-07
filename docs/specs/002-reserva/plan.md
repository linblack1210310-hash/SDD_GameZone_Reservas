# Plan 002 - Crear reservas, evitar solapes y enviar confirmación

## Alcance
Implementar POST /api/reservas, validación y persistencia de reservas confirmadas en Neon, rechazo de horarios solapados, notificación mediante Cloudflare Worker + Resend y formulario Angular. Mantener los nombres de campo `jugadorNombre` y `jugadorEmail` del contrato existente y los nombres de código en inglés. No incluir edición, pagos ni autenticación.

## Decisiones de implementación
- Seguir los patrones y la configuración existentes de Spring Boot, Angular y las pruebas actuales.
- Los intervalos son [horaInicio, horaFin): dos reservas contiguas son válidas; solo hay cruce si nuevaInicio < existenteFin y nuevaFin > existenteInicio, para la misma sala, fecha y estado CONFIRMADA.
- Validar en servidor los campos requeridos, email, fecha no pasada, horaFin posterior a horaInicio y sala existente/activa.
- El POST responde siempre 201 una vez persistida la reserva. El cuerpo incluye la reserva creada (`id`, `salaId`, `salaNombre`, `jugadorNombre`, `jugadorEmail`, `fecha`, `horaInicio`, `horaFin`, `estado`), `notificacionEnviada` y `mensaje`.
- Si el Worker/Resend falla, no revertir la reserva; responder 201, `notificacionEnviada: false` y un mensaje claro de que la reserva está confirmada pero el correo no pudo enviarse.
- Usar el payload de `contracts/worker-notify.json`, construir la URL del Worker desde configuración y mantener `RESEND_API_KEY` como secret fuera del repositorio.
- Las pruebas no deben depender de enviar correo real. El smoke test real solo se ejecuta con un entorno autorizado y configurado.
- Las dependencias de Worker autorizadas son las mínimas para TypeScript, Wrangler y Vitest; no añadir dependencias de backend/frontend sin aprobación.

## Backend
1. Agregar `Reservation` y su estado, relación con `Room`, DTOs y mapeo JSON consistente con OpenAPI.
2. Implementar consulta de solape para sala/fecha/estado CONFIRMADA. Proteger la creación transaccional contra carreras serializando creaciones por sala.
3. Validar entradas en el servidor; mapear entrada inválida a 400 y solape a 409 con un cuerpo `{ "mensaje": "..." }`.
4. Implementar `ReservationService`, cliente HTTP de notificaciones configurable y `ReservationController` POST /api/reservas.
5. Persistir primero; un fallo de notificación debe producir el cuerpo 201 acordado sin deshacer la reserva.

## Worker
1. Crear el proyecto TypeScript/Wrangler en `worker-notificaciones/`.
2. Implementar POST /notify, validar el payload y enviar correo CONFIRMACION mediante Resend usando `RESEND_API_KEY`; limitar la espera al proveedor a 8 segundos para cumplir el objetivo de respuesta menor a 10 segundos.
3. Responder explícitamente ante payload inválido, secret ausente o fallo de Resend.

## Frontend
1. Agregar el servicio Angular para POST /api/reservas mediante la ruta relativa `/api/reservas`.
2. Crear formulario standalone para sala, fecha, horas, nombre y email; bloquear envío inválido, mostrar estado de envío y errores HTTP, y presentar el resultado de notificación.

## Contratos
`contracts/openapi.yaml` describe el cuerpo 201 de éxito y de notificación fallida con los nombres de campo existentes, además de errores 400/409. `contracts/worker-notify.json` define el payload de confirmación usado por backend y Worker.

## Pruebas
- Backend: `cd backend && ./mvnw test`. Probar validaciones, solape exacto/parcial, intervalo contiguo, otra sala/fecha y estado cancelado; controller 201/400/409; cliente HTTP con Worker simulado y fallo remoto sin rollback.
- Frontend: `cd frontend && ng test --watch=false`. Probar request HTTP, campos/email inválidos sin envío, éxito con y sin correo y errores del servidor.
- Worker: `cd worker-notificaciones && npm test`. Probar CONFIRMACION válida, payload inválido, falta de secret y error de Resend.
- Smoke de Neon y correo real: solo en entorno autorizado/configurado, después de las pruebas automatizadas; limpiar datos de prueba si es posible. No exponer ni registrar secretos.

## Cierre
Marcar cada task [x] solo cuando pasen sus pruebas. El smoke real de Neon/Resend (T13) queda pospuesto a la spec 004 por decisión del usuario; su criterio de aceptación continúa pendiente. Para esta entrega, verificar las tasks T1-T12 y las tasks aplicables de `000-setup`; comprobar que `origin` sea `https://github.com/linblack1210310-hash/SDD_GameZone_Reservas.git`; revisar el alcance; crear un commit descriptivo de T1-T12 con el trailer Co-authored-by requerido y ejecutar `git push origin main`.
