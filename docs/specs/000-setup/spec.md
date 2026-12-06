# 000 - Setup del proyecto

## Objetivo
Tener backend Spring Boot y frontend Angular arrancando y comunicándose, con conexión a Neon y health check.

## Historias
- Como desarrollador, quiero levantar backend y frontend con un comando cada uno.
- Como desarrollador, quiero ejecutar pruebas de cada proyecto con un comando.
- Como desarrollador, quiero que el backend conecte a Neon desde variables de entorno.

## Criterios de aceptación
- [ ] GET http://localhost:8080/api/health responde {"status":"ok"}
- [ ] http://localhost:4200 muestra "GameZone" y "API: ok" leyendo /api/health
- [ ] Backend conecta a Neon (DATABASE_URL) sin exponer credenciales en código
- [ ] ./mvnw test y ng test pasan con al menos 1 prueba cada uno
- [ ] contracts/openapi.yaml existe con /api/health

## Fuera de alcance
- Salas, reservas, correos, despliegue.