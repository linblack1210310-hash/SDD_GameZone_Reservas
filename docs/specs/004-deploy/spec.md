# 004 - Despliegue CLI + secretos

## Objetivo
Desplegar backend (Render), frontend (Vercel), worker (Cloudflare) y BD (Neon) por CLI, con secretos fuera del repo y CORS configurado.

## Historias
- Como desarrollador, quiero desplegar todo con un script por CLI.
- Como usuario, quiero que las rutas `/api/*` del frontend desplegado lleguen al backend de Render para poder reservar.
- Como auditor, quiero 0 secretos en el repositorio.

## Criterios de aceptación
- [ ] render.yaml define el servicio web Docker con env vars
- [ ] deploy.ps1 y deploy.sh validan los requisitos antes de desplegar y orquestan wrangler deploy, vercel --prod y Deploy Hook de Render
- [ ] Los scripts no crean repositorios, no ejecutan git add/commit ni hacen push como efecto secundario del despliegue
- [ ] Con Root Directory `frontend`, Vercel publica el build de Angular desde `dist/frontend/browser` según `angular.json` y `vercel.json`
- [ ] Vercel reenvía `/api/*` a la función proxy ubicada dentro de `frontend/api/`; el proxy usa `BACKEND_API_URL` y conserva método, query, body y respuesta
- [ ] El fallback SPA de Vercel excluye `/api/*`; `/api/health` ejecuta la función proxy y devuelve el cuerpo del backend, no `index.html` ni una respuesta vacía
- [ ] Backend en Render responde HTTPS /api/health
- [ ] Frontend en Vercel carga y reserva
- [ ] Worker en Cloudflare usa `https://api.resend.com/emails` y `onboarding@resend.dev` como variables no secretas; `RESEND_API_KEY` se configura como secret y `/notify` informa los errores de envío
- [ ] El Worker solo confirma notificación tras recibir una respuesta válida de Resend y el backend solo marca la notificación como aceptada ante una confirmación JSON explícita del Worker
- [ ] El payload JSON que serializa el backend coincide exactamente con `contracts/worker-notify.json` y el Worker valida el mismo conjunto de campos y formatos
- [ ] La interfaz muestra explícitamente el estado de notificación y el mensaje devuelto al crear y cancelar una reserva
- [ ] Worker en Cloudflare acepta el envío de correo mediante Resend
- [ ] CORS acepta dominio Vercel
- [ ] No hay credenciales reales en archivos versionados ni en el historial; las búsquedas se hacen sin exponer valores en la salida
- [ ] deploy.md documenta comandos y evidencias

## Fuera de alcance
- CI/CD avanzado, monitoreo, escalado.