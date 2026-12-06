# Tasks 000 - Setup del proyecto

## Reglas de ejecución

- Una task se ejecutará en una sola sesión de trabajo.
- Cada task terminará únicamente después de ejecutar su prueba correspondiente
  y obtener un resultado exitoso.
- Las pruebas backend usan `cd backend && ./mvnw test`.
- Las pruebas frontend usan
  `cd frontend && ng test --watch=false --browsers=ChromeHeadless`.
- No se marcará una task como completada mientras quede una prueba fallando.

## Tasks

- [x] T1: Crear el proyecto backend Spring Boot 3.4 con Java 21 y Maven wrapper.
  - Generar el proyecto mínimo por Spring Initializr o herramienta equivalente.
  - Asegurar `pom.xml`, `mvnw`, `mvnw.cmd`, clase aplicativa y estructura `src`.
  - Usar solamente Spring Web, Spring Data JPA, Spring Validation y PostgreSQL
    dentro de las dependencias requeridas.
  - Prueba: `cd backend && ./mvnw test`.

- [x] T2: Revisar y completar el empaquetado del backend.
  - Confirmar `backend/Dockerfile` como build multi-stage con JRE 21.
  - Confirmar `backend/.dockerignore` sin excluir archivos necesarios al build.
  - Prueba: verificación de build Maven ejecutada desde la task y
    `cd backend && ./mvnw test`.

- [x] T3: Configurar las variables del backend.
  - Revisar `backend/src/main/resources/application.yaml`.
  - Configurar `DATABASE_URL`, `WORKER_URL` y `FRONTEND_ORIGIN` mediante
    variables de entorno, sin valores sensibles versionados.
  - Mantener PostgreSQL/Neon con SSL requerido por la URL de entorno.
  - Prueba: `cd backend && ./mvnw test`.

- [x] T4: Implementar el health check del backend.
  - Crear `HealthController` con `GET /api/health`.
  - Devolver HTTP 200 y el cuerpo JSON `{"status":"ok"}`.
  - Crear `HealthControllerTest` con MockMvc.
  - Prueba: `cd backend && ./mvnw test` y comprobación manual del endpoint.

- [x] T5: Crear el proyecto frontend Angular 22 standalone.
  - Generar `frontend/` con standalone components, routing y CSS.
  - Confirmar scripts y configuración Angular CLI.
  - Prueba mínima inicial de Angular.
  - Prueba: `cd frontend && ng test --watch=false --browsers=ChromeHeadless`.

- [x] T6: Conectar el frontend al health check.
  - Registrar `HttpClient` en `app.config.ts`.
  - Configurar el consumo de `/api/health` sin exponer credenciales.
  - Hacer que `AppComponent` muestre `GameZone` y `API: ok` al obtener éxito.
  - Actualizar o crear la prueba mínima de `AppComponent`.
  - Prueba: `cd frontend && ng test --watch=false --browsers=ChromeHeadless`.

- [x] T7: Completar contratos y configuración de entorno.
  - Revisar `contracts/openapi.yaml` y añadir `GET /api/health`.
  - Documentar 200 con el ejemplo `{"status":"ok"}`.
  - Revisar `.env.example` y `.gitignore`; ningún secreto real debe quedar
    versionado.
  - Prueba: validación disponible del contrato y `cd backend && ./mvnw test`.

- [x] T8: Verificar todos los criterios de aceptación.
  - Arrancar backend en el puerto 8080 y verificar `/api/health`.
  - Arrancar frontend en el puerto 4200 y comprobar `GameZone` y `API: ok`.
  - Ejecutar nuevamente ambas suites de pruebas.
  - Registrar evidencia de comandos y respuestas HTTP.
  - Prueba final:
    `cd backend && ./mvnw test` y
    `cd frontend && ng test --watch=false --browsers=ChromeHeadless`.