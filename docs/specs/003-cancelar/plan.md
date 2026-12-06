# Plan 003

## Backend
- ReservaService.listar(fecha opcional).
- ReservaController GET /api/reservas?fecha=.
- ReservaService.cancelar(id) → 404 si no existe, 200 si ok.
- ReservaController PATCH /api/reservas/{id}/cancelar.
- NotificacionClient.cancelacion() → Worker tipo=CANCELACION.

## Worker
- Rama CANCELACION en src/index.ts con HTML de cancelación.

## Frontend
- ReservasListComponent con input date y botón cancelar.

## Contratos
- openapi.yaml GET y PATCH; worker-notify.json tipo CANCELACION.

## Pruebas
- ReservaControllerTest (GET 200, PATCH 200/404).
- reservas-list.component.spec.ts.
- worker test rama CANCELACION.