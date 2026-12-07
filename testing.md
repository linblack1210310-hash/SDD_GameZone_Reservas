# Testing — GameZone Reservas

## Backend (JUnit 5 + MockMvc)
- HealthControllerTest: GET /api/health → 200 {"status":"ok"}
- DataInitializerTest: siembra 5 salas solo si tabla vacía (idempotente)
- SalaControllerTest: GET /api/salas → 200 + 5 elementos
- ReservationRequestTest: email, fecha pasada, campos requeridos y horaFin<=horaInicio
- ReservationPersistenceServiceTest: solape exacto/parcial, intervalo contiguo y sala inactiva
- ReservationServiceTest: envío exitoso y fallo de notificación sin revertir la reserva
- ReservationControllerTest: POST 201/400/409 y cuerpo de respuesta aprobado
- WorkerNotificationClientTest: MockRestServiceServer verifica URL, payload y fallo remoto

Comando: cd backend && ./mvnw test

## Frontend (ng test)
- sala.service.spec.ts: usa URL /api/salas y verbo GET
- sala-list.component.spec.ts: renderiza 5 tarjetas
- reserva.service.spec.ts: POST a /api/reservas
- reserva-form.component.spec.ts: email inválido no llama al servicio; campos vacíos bloquean
- reservas-list.component.spec.ts: filtro por fecha y botón cancelar

Comando: cd frontend && ng test --watch=false

## Worker (Vitest)
- index.test.ts: CONFIRMACION válida llama a Resend con payload correcto
- index.test.ts: rechaza payload inválido y configuración incompleta
- index.test.ts: reporta fallos de Resend sin exponer su respuesta
- `npm run typecheck`: valida tipos TypeScript

Comando: cd worker-notificaciones && npm test

## Smoke test de despliegue (manual en deploy.md)
- curl https://<backend>.onrender.com/api/health → {"status":"ok"}
- curl https://<backend>.onrender.com/api/salas → 5 salas
- Abrir https://<frontend>.vercel.app → reservar → correo llega
- Cancelar → correo de cancelación llega
- git log -p | grep "re_" → 0 resultados (sin secretos)