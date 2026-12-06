# Plan 000 - Setup del proyecto

## Alcance del plan

Preparar la base ejecutable de GameZone Reservas para que backend y frontend
arranquen localmente, el backend pueda leer configuración por entorno y el
health check sea compartido mediante el contrato OpenAPI.

No se implementarán catálogo, reservas, notificaciones ni despliegue.

## Estado inicial conocido

- Existe `backend/Dockerfile`, `backend/.dockerignore` y
  `backend/src/main/resources/application.yaml`.
- Existen contratos y archivos de entorno en la raíz.
- No existe todavía el proyecto frontend completo ni el código Spring Boot
  mínimo necesario.

Cada archivo existente se revisará antes de editarlo para preservar el trabajo
ya presente.

## Backend

1. Crear el proyecto Spring Boot 3.4 con Java 21 y Maven wrapper.
2. Incluir las dependencias cerradas necesarias para esta spec:
   Spring Web, Spring Data JPA, Spring Validation y PostgreSQL driver.
3. Configurar `application.yaml` con variables de entorno:
   - `DATABASE_URL`
   - `WORKER_URL`
   - `FRONTEND_ORIGIN`
4. Implementar `GET /api/health`, que devuelva HTTP 200 y
   `{"status":"ok"}`.
5. Mantener el `Dockerfile` como construcción multi-stage con JRE 21 y revisar
   el `.dockerignore`.
6. La conexión a PostgreSQL Neon se valida por configuración; no se incluirán
   credenciales reales ni formato de URL sensible en código o archivos versionados.

## Frontend

1. Crear `frontend/` con Angular 22, standalone components, routing y CSS.
2. Registrar `HttpClient` en `app.config.ts`.
3. Configurar el servicio o el acceso HTTP mínimo para consumir
   `/api/health`.
4. Mostrar en `AppComponent`:
   - el texto `GameZone`;
   - el estado de la API como `API: ok` cuando la respuesta sea exitosa.
5. Ejecutar localmente en el puerto 4200.

Para desarrollo local se usará una opción de proxy hacia
`http://localhost:8080/api` si es necesaria para evitar CORS durante el
consumo de `/api/health`. La URL final no se fijará con una credencial ni se
convertirá en un secreto.

## Contratos y entorno

1. Revisar y completar `contracts/openapi.yaml` con `GET /api/health`,
   respuesta 200 y ejemplo `{ "status": "ok" }`.
2. Revisar `.env.example` y documentar solamente variables sin valores reales:
   `DATABASE_URL`, `WORKER_URL`, `FRONTEND_ORIGIN`.
3. Revisar `.gitignore` para excluir `.env`, artefactos de build y módulos
   instalados, sin excluir el código fuente.

## Pruebas

### Backend

- `HealthControllerTest` con MockMvc:
  - HTTP 200;
  - cuerpo JSON con `status: ok`.
- Comando mínimo: `cd backend && ./mvnw test`.

### Frontend

- Prueba mínima de `AppComponent`:
  - muestra `GameZone`;
  - con una respuesta simulada de `/api/health`, muestra `API: ok`.
- Comando mínimo:
  `cd frontend && ng test --watch=false --browsers=ChromeHeadless`.

Si el entorno no dispone de ChromeHeadless, se resolverá el bloqueo antes de
continuar sin convertir el resultado en una prueba falsa.

## Secuencia de ejecución

Las tareas se ejecutarán en el orden:

1. Backend y wrapper Maven.
2. Empaquetado Docker.
3. Configuración de entorno.
4. Health check y prueba backend.
5. Frontend Angular.
6. Integración visual HTTP y prueba frontend.
7. Contratos y archivos de entorno.
8. Verificación final de todos los criterios de aceptación.

## Criterios de aceptación a verificar

- `GET http://localhost:8080/api/health` responde `{"status":"ok"}`.
- `http://localhost:4200` muestra `GameZone` y `API: ok`.
- El backend lee `DATABASE_URL` sin credenciales versionadas.
- `./mvnw test` pasa con al menos una prueba.
- `ng test --watch=false --browsers=ChromeHeadless` pasa con al menos una prueba.
- `contracts/openapi.yaml` existe y contiene `/api/health`.