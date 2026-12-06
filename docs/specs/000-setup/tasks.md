# Tasks 000 - Setup del proyecto

## Reglas de ejecución

- Una task se ejecutará en una sola sesión de trabajo.
- Cada task terminará únicamente después de ejecutar su prueba correspondiente
  y obtener un resultado exitoso.
- Las pruebas backend usan `cd backend && ./mvnw test`.
- Las pruebas frontend usan
  `cd frontend && ng test --watch=false`.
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
  - Importar `.env` raíz opcionalmente durante el desarrollo local.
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
  - Prueba: `cd frontend && ng test --watch=false`.

- [x] T6: Conectar el frontend al health check.
  - Registrar `HttpClient` en `app.config.ts`.
  - Configurar el consumo de `/api/health` sin exponer credenciales.
  - Hacer que `AppComponent` muestre `GameZone` y `API: ok` al obtener éxito.
  - Actualizar o crear la prueba mínima de `AppComponent`.
  - Prueba: `cd frontend && ng test --watch=false`.

- [x] T7: Completar contratos y configuración de entorno.
  - Revisar `contracts/openapi.yaml` y añadir `GET /api/health`.
  - Documentar 200 con el ejemplo `{"status":"ok"}`.
  - Revisar `.env.example` y `.gitignore`; ningún secreto real debe quedar
    versionado.
  - Prueba: validación disponible del contrato y `cd backend && ./mvnw test`.

- [x] T8: Normalizar la URL PostgreSQL de Neon para el datasource.
  - Cargar el `.env` raíz opcionalmente y permitir que las variables del proceso
    prevalezcan sobre el archivo.
  - Aceptar `postgresql://usuario:contraseña@host/base?sslmode=require` y la
    variante con prefijo `jdbc:`.
  - Construir una URL JDBC sin credenciales y configurar usuario/contraseña en
    propiedades separadas del datasource.
  - Preservar host, puerto, base de datos y parámetros de conexión; no incluir
    la URL completa en errores ni logs.
  - Añadir pruebas unitarias para URI válida, prefijo JDBC, credenciales
    codificadas y entradas inválidas.
  - Prueba: `cd backend && ./mvnw test`.

- [x] T9: Verificar todos los criterios de aceptación.
  - Arrancar backend en el puerto 8080 y verificar `/api/health`.
  - Confirmar conexión con Neon a partir de `DATABASE_URL` sin imprimir
    credenciales.
  - Arrancar frontend en el puerto 4200 y comprobar `GameZone` y `API: ok`.
  - Ejecutar nuevamente ambas suites de pruebas.
  - Registrar evidencia de comandos y respuestas HTTP.
  - Prueba final:
    `cd backend && ./mvnw test` y
    `cd frontend && ng test --watch=false`.
  - Evidencia (2026-12-05): backend/frontend levantados; health devuelve
    `{"status":"ok"}`; parser acepta la URI PostgreSQL/JDBC y sus pruebas
    pasan; ambas suites pasan (backend 8/8, frontend 5/5).