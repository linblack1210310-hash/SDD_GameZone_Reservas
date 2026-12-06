# Tasks 001 - Catálogo de salas + seed

## Reglas

- Ejecutar una task a la vez y su prueba antes de empezar la siguiente.
- Marcar `[x]` solamente si la prueba de esa task pasa.
- No añadir dependencias.
- El runner frontend instalado es Vitest; usar `ng test --watch=false`.
- Valores de capacidad y tarifa son provisionales/demostrativos, autorizados
  por el usuario. No se asignará moneda en la UI.

## Tasks

- [x] T1: Crear entidad JPA `Room` y `RoomRepository`.
  - Incluir id generado, nombre, plataforma, capacidad, tarifaHora como
    `BigDecimal` y activa.
  - Prueba: `cd backend && ./mvnw test` (compilación y suite existentes).

- [x] T2: Crear seed idempotente y `DataInitializerTest`.
  - Sembrar exactamente VR, PC Gamer, PS5, Xbox Series X y Switch 2 solo cuando
    el repositorio esté vacío.
  - Usar valores demo aprobados en plan.md.
  - Probar seed de cinco salas y que la segunda ejecución no repita el seed.
  - Prueba: `cd backend && ./mvnw test`.

- [x] T3: Crear `RoomService`, `RoomController` y sus pruebas.
  - Exponer `GET /api/salas` con HTTP 200 y lista del servicio.
  - Probar una respuesta con cinco objetos y todos los campos del contrato.
  - Prueba: `cd backend && ./mvnw test`.

- [x] T4: Actualizar contrato OpenAPI de `GET /api/salas`.
  - Definir respuesta 200 y schema `Sala` alineado al JSON real del backend.
  - Prueba: revisar contenido del contrato y ejecutar
    `cd backend && ./mvnw test`.

- [x] T5: Crear tipo y `RoomService` en Angular con su prueba.
  - Solicitar `GET /api/salas`.
  - Verificar ruta, verbo y respuesta usando el backend HTTP de pruebas de
    Angular.
  - Prueba: `cd frontend && ng test --watch=false`.

- [x] T6: Crear componente standalone de catálogo, ruta y prueba.
  - Mostrar nombre, capacidad y tarifa/hora de cada sala.
  - Probar cinco tarjetas y estado de error de carga.
  - Añadir el componente a la ruta raíz.
  - Prueba: `cd frontend && ng test --watch=false`.

- [x] T7: Verificar criterios de aceptación.
  - Ejecutar suite backend y frontend completas.
  - Con `DATABASE_URL` Neon válida, verificar `/api/salas`, los cinco registros
    y ausencia de duplicados tras reinicio.
  - Verificar frontend en `http://localhost:4200` con cinco tarjetas.
  - Documentar resultados y limitaciones de entorno.
  - Pruebas:
    `cd backend && ./mvnw test`
    y `cd frontend && ng test --watch=false`.
  - Evidencia (2026-12-05): `/api/salas` devolvió VR, PC Gamer, PS5,
    Xbox Series X y Switch 2 (5 registros) antes y después de reiniciar el
    backend; `/api/health` devolvió `{"status":"ok"}`; el navegador mostró
    `GameZone`, `API: ok` y cinco tarjetas. Suites finales: backend 8/8 y
    frontend 5/5. `.env` está ignorado por Git y sus valores no se imprimieron.
