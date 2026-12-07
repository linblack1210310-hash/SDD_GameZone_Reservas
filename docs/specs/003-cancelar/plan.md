# Plan 003 - Listar y cancelar reservas

## Alcance
Implementar el listado de reservas con filtro opcional por fecha, cancelación de reservas confirmadas liberando el horario, notificación de cancelación mediante el Worker existente y una vista Angular con filtro y acción de cancelar. Mantener los nombres de campo actuales de OpenAPI y los nombres de código en inglés.

La prueba de correo real contra un Worker desplegado queda fuera de esta spec y se reserva para la spec 004; aquí se prueban Worker y cliente HTTP con Resend simulado.

## Decisiones propuestas para aprobar y reflejar primero en `spec.md`
- GET sin `fecha` devuelve todas las reservas; con `fecha` devuelve solo las de ese día.
- El listado se ordena de forma estable por fecha, hora de inicio e id ascendente.
- Cancelar una reserva CONFIRMADA cambia su estado a CANCELLED; las consultas de solape de la spec 002 ya excluyen ese estado y liberan el horario.
- Cancelar una reserva ya CANCELADA se propone como operación idempotente: 200 con estado CANCELADA y sin enviar un segundo correo.
- El cambio de estado se confirma en base de datos antes de notificar. Si Worker/Resend falla, no se revierte la cancelación: responder 200 con `estado: CANCELADA`, `notificacionEnviada: false` y un mensaje claro.
- La respuesta 200 de cancelación incluye los campos de la reserva y el resultado de notificación, usando `jugadorNombre` y `jugadorEmail`.
- Actualizar `contracts/openapi.yaml` y `contracts/worker-notify.json` para describir GET, PATCH, errores y ambos tipos de notificación (`CONFIRMACION` y `CANCELACION`).

## Backend
1. Añadir a `ReservationRepository` consultas para obtener todas las reservas ordenadas y filtrar por fecha, además de bloqueo de fila para serializar cancelaciones concurrentes.
2. Extender `ReservationPersistenceService` para listar como DTOs (sin serializar la relación LAZY) y cancelar dentro de una transacción.
3. Extender `ReservationService` para publicar la notificación de cancelación después del commit y devolver explícitamente el resultado, sin duplicar correo en cancelaciones repetidas.
4. Extender `NotificationClient`, `WorkerNotificationClient` y el DTO del Worker con el tipo CANCELACION.
5. Añadir GET `/api/reservas` y PATCH `/api/reservas/{id}/cancelar` en `ReservationController`; devolver 404 si no existe el id y 400 si el parámetro fecha no es válido.

## Worker
Ampliar `POST /notify` para aceptar CONFIRMACION y CANCELACION, validar el payload, construir plantillas HTML específicas y escapar los valores proporcionados por el jugador. Mantener configuración por variables/secrets, el timeout existente y respuestas explícitas para errores de configuración, validación y Resend.

## Frontend
1. Extender `ReservationService` con GET opcional por fecha y PATCH de cancelación, mapeando contratos a modelos en inglés.
2. Crear `ReservationsListComponent` standalone con filtro de fecha, tabla ordenada recibida del backend, estado de carga/error y botón de cancelar solo para reservas CONFIRMADA. Tras cancelar, reflejar el estado y mostrar el mensaje de notificación, incluso cuando el correo falle.
3. Integrar la lista en la pantalla existente sin cambiar la ruta ni el flujo de creación de reservas.

## Pruebas
- Backend: `cd backend && ./mvnw test`. Probar listado sin filtro/con fecha/orden, cancelación 200/404/fecha inválida, liberación del horario al cambiar el estado, repetición idempotente sin segundo correo y fallo de Worker sin revertir la cancelación. Usar mocks para repositorios/Worker.
- Frontend: `cd frontend && ng test --watch=false`. Probar GET con y sin query, PATCH, filtro, render de estado, botón solo para CONFIRMADA, errores y actualización tras cancelar con o sin notificación.
- Worker: `cd worker-notificaciones && npm test` y `npm run typecheck`. Probar payload CANCELACION, contenido/escape HTML, rechazo de payload/configuración inválida, error y timeout de Resend, preservando pruebas de CONFIRMACION.
- Validar que OpenAPI YAML y JSON Schema parseen. No invocar Resend real, Neon ni el Worker desplegado en esta spec.
- Ejecutar `cd frontend && npm run build` y `cd worker-notificaciones && npx wrangler deploy --dry-run` como verificaciones locales.

## Cierre
Completar cada task de código junto con sus pruebas y marcarla [x] solo si pasan. Verificar los criterios locales y las tasks aplicables de `000-setup`; revisar `origin`; ejecutar `git add .`; crear un commit descriptivo con el trailer Co-authored-by requerido y hacer `git push origin main`. La prueba real con Worker/Resend desplegado queda pendiente para la spec 004.
