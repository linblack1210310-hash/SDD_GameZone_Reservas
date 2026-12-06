# Plan 001 - Catálogo de salas + seed

## Alcance

Persistir y exponer el catálogo de cinco salas de GameZone e integrarlo en la
pantalla principal de Angular. El seed se ejecutará al iniciar Spring Boot solo
cuando el repositorio esté vacío. No se modificarán ni eliminarán salas desde
la API.

Las capacidades y tarifas no están fijadas por producto/spec. Se usarán datos
demo provisionales autorizados por el usuario:

| Sala | Capacidad | Tarifa/hora (valor demo) |
| --- | ---: | ---: |
| VR | 2 | 30000 |
| PC Gamer | 1 | 15000 |
| PS5 | 4 | 20000 |
| Xbox Series X | 4 | 20000 |
| Switch 2 | 4 | 18000 |

No se asumirá ni se mostrará una moneda, ya que el producto no especifica una.

## Backend

1. Crear la entidad JPA `Sala` con id generado, nombre, plataforma, capacidad,
   tarifa por hora (`BigDecimal`) y estado activo.
2. Crear `SalaRepository` extendiendo `JpaRepository<Sala, Long>`.
3. Crear un inicializador de datos que consulte el total y persista exactamente
   las cinco salas demo solo cuando el total sea cero.
4. Crear `RoomService` y endpoint `GET /api/salas`, que devuelva la lista del
   repositorio.
5. El endpoint devolverá campos de la entidad en camelCase JSON (`id`, `nombre`,
   `plataforma`, `capacidad`, `tarifaHora`, `activa`).

## Frontend

1. Crear un tipo `Sala` para los campos usados por la UI.
2. Crear `SalaService` con petición `GET /api/salas`.
3. Crear un componente standalone de lista con una tarjeta por sala y mostrar
   nombre, capacidad y tarifa/hora.
4. Añadir la lista a la ruta raíz de la aplicación.
5. Mostrar explícitamente los estados de carga y error; no mostrar datos demo
   como si fueran respuesta exitosa de API.

## Contrato API

Actualizar `contracts/openapi.yaml` para documentar respuesta 200 de
`GET /api/salas` como arreglo de objetos `Sala`, incluyendo todos los campos
que devuelve el backend.

## Pruebas

### Backend

- `DataInitializerTest`: con repositorio vacío persiste cinco salas y una
  segunda ejecución no vuelve a sembrarlas.
- `RoomServiceTest`: delega la lectura de salas al repositorio.
- `RoomControllerTest`: `GET /api/salas` devuelve 200 y cinco objetos.
- Comando: `cd backend && ./mvnw test`.

Las pruebas unitarias usarán los mocks de `spring-boot-starter-test` ya
incluidos; no se añadirá otra dependencia ni se requerirá una base externa.

### Frontend

- `sala.service.spec.ts`: realiza GET a `/api/salas` y entrega el arreglo
  recibido.
- `sala-list.component.spec.ts`: muestra las cinco tarjetas con nombre,
  capacidad y tarifa cuando recibe cinco salas; cubre error de carga.
- Comando: `cd frontend && ng test --watch=false` (Angular CLI con Vitest,
  según la configuración instalada).

## Verificación de aceptación

1. Ejecutar backend tests después de cada task backend; frontend tests después
   de cada task frontend.
2. Ejecutar suite backend y frontend completas al final.
3. Arrancar el backend con `DATABASE_URL` disponible para validar el seed y
   `/api/salas` sobre la base de datos configurada; comprobar reinicio sin
   duplicados cuando el acceso a Neon esté disponible.
4. Arrancar frontend con backend para comprobar cinco tarjetas en la ruta raíz.
5. Revisar el contrato actualizado y la lista final de tasks.

La verificación real contra Neon depende de que exista `DATABASE_URL` válido;
las pruebas automatizadas no sustituirán esa comprobación por una simulación.
