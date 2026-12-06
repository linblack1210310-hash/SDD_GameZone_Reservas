# Plan 001

## Backend
- Entidad Sala (id, nombre, plataforma, capacidad, tarifaHora, activa).
- SalaRepository (JpaRepository).
- DataInitializer (CommandLineRunner) siembra 5 si count==0.
- SalaService + SalaController GET /api/salas.

## Frontend
- sala.service.ts (GET /api/salas).
- SalaListComponent renderiza 5 tarjetas.

## Contratos
- openapi.yaml agrega /api/salas y schema Sala.

## Pruebas
- DataInitializerTest (siembra e idempotencia).
- SalaControllerTest (200, 5).
- sala.service.spec.ts, sala-list.component.spec.ts.