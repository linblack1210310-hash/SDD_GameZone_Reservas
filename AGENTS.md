# AGENTS.md

GameZone Reservas: app web para reservar 5 salas gaming (VR, PC, PS5, Xbox Series X, Nintendo Switch 2) con anti-solape de horarios y notificaciones por correo vía Cloudflare Worker + Resend.

## Documentación
- Producto: product.md
- Stack: tech-stack.md
- Arquitectura: docs/architecture.md
- Pruebas: testing.md
- Specs: docs/specs/NNN-nombre/
- Contratos API: contracts/
- Despliegue: deploy.md

## Flujo de trabajo
1. No escribas código sin una spec aprobada en docs/specs/NNN-nombre/spec.md.
2. Antes de programar, escribe plan.md (con sección Pruebas) y tasks.md en la carpeta de la spec.
3. Haz una task a la vez, con sus pruebas, y márcala con [x] solo si las pruebas pasan.
4. Si algo cambia, corrige primero la spec y luego el código.
5. Al finalizar y aprobar todas las tasks de cualquier spec (incluidos los cambios pendientes de la spec 000), verifica que `origin` apunte a `https://github.com/linblack1210310-hash/SDD_GameZone_Reservas.git`, ejecuta `git add .`, crea un commit con un mensaje descriptivo de la spec completada y ejecuta `git push origin main`.

## Comandos
- Backend dev: cd backend && ./mvnw spring-boot:run (puerto 8080)
- Pruebas backend: cd backend && ./mvnw test
- Frontend dev: cd frontend && ng serve (puerto 4200)
- Pruebas frontend: cd frontend && ng test
- Worker dev: cd worker-notificaciones && npx wrangler dev
- Pruebas worker: cd worker-notificaciones && npm test
- Deploy todo: ./deploy.ps1 (Windows) o ./deploy.sh (bash)

## Reglas
- Toda spec debe tener pruebas unitarias mínimas por capa.
- No agregues dependencias sin preguntar.
- Código y nombres en inglés, docs en español.
- Secretos solo en .env (no commiteado) y en secrets de Render/Cloudflare.
- No hardcodear URLs ni API keys.