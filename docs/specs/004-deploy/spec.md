# 004 - Despliegue CLI + secretos

## Objetivo
Desplegar backend (Render), frontend (Vercel), worker (Cloudflare) y BD (Neon) por CLI, con secretos fuera del repo y CORS configurado.

## Historias
- Como desarrollador, quiero desplegar todo con un script por CLI.
- Como auditor, quiero 0 secretos en el repositorio.

## Criterios de aceptación
- [ ] render.yaml define el servicio web Docker con env vars
- [ ] deploy.ps1 y deploy.sh orquestan gh, vercel --prod, wrangler deploy y Deploy Hook de Render
- [ ] Backend en Render responde HTTPS /api/health
- [ ] Frontend en Vercel carga y reserva
- [ ] Worker en Cloudflare envía correo real
- [ ] CORS acepta dominio Vercel
- [ ] 0 secretos en repo (git log -p | grep re_ sin resultados)
- [ ] deploy.md documenta comandos y evidencias

## Fuera de alcance
- CI/CD avanzado, monitoreo, escalado.