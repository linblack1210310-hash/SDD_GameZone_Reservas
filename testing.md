# Testing — GameZone Reservas

## Backend (JUnit 5 + MockMvc)
- HealthControllerTest: GET /api/health → 200 {"status":"ok"}
- DataInitializerTest: siembra 5 salas solo si tabla vacía (idempotente)
- SalaControllerTest: GET /api/salas → 200 + 5 elementos
- ReservaServiceTest: validaciones (email, fecha pasada, horaFin<=horaInicio)
- ReservaServiceTest: solape exacto/parcial/sin solape → excepción o éxito
- ReservaControllerTest: POST 201, 400, 409; GET 200; PATCH 200/404
- NotificacionClientTest: MockRestServiceServer verifica URL y payload

Comando: cd backend && ./mvnw test

## Frontend (ng test)
- sala.service.spec.ts: usa URL /api/salas y verbo GET
- sala-list.component.spec.ts: renderiza 5 tarjetas
- reserva.service.spec.ts: POST a /api/reservas
- reserva-form.component.spec.ts: email inválido no llama al servicio; campos vacíos bloquean
- reservas-list.component.spec.ts: filtro por fecha y botón cancelar

Comando: cd frontend && ng test --watch=false --browsers=ChromeHeadless

## Worker (Vitest)
- index.test.ts: POST /notify con tipo CONFIRMACION llama a Resend con payload correcto
- index.test.ts: tipo CANCELACION envía correo de cancelación
- index.test.ts: sin RESEND_API_KEY responde 500

Comando: cd worker-notificaciones && npm test

## Smoke test de despliegue (manual en deploy.md)
- curl https://<backend>.onrender.com/api/health → {"status":"ok"}
- curl https://<backend>.onrender.com/api/salas → 5 salas
- Abrir https://<frontend>.vercel.app → reservar → correo llega
- Cancelar → correo de cancelación llega
- git log -p | grep "re_" → 0 resultados (sin secretos)