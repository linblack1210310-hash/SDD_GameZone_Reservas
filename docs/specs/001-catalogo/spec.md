# 001 - Catálogo de salas + Seed

## Objetivo
Mostrar las 5 salas gaming con capacidad y tarifa, sembradas automáticamente en BD.

## Historias
- Como jugador, quiero ver las 5 salas con sus características para elegir.
- Como desarrollador, quiero que las salas se siembren solas al arrancar.

## Criterios de aceptación
- [ ] Al arrancar con BD vacía, se insertan exactamente 5 salas (VR, PC Gamer, PS5, Xbox Series X, Switch 2)
- [ ] Reiniciar backend no duplica salas (idempotente)
- [ ] GET /api/salas responde 200 con 5 objetos
- [ ] Frontend muestra las 5 salas en tarjetas con nombre, capacidad y tarifa
- [ ] Pruebas backend y frontend pasan

## Fuera de alcance
- Editar/borrar salas, imágenes, filtros.