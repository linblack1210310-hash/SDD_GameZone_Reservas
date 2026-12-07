# Deploy — GameZone Reservas (100% CLI)

## Prerrequisitos
- gh, vercel, wrangler, curl, git, java 21, node 22
- Cuentas: Neon, Resend, Render, Vercel, Cloudflare, GitHub

## Variables (.env, NO commitear)
DATABASE_URL=postgresql://...?sslmode=require
WORKER_URL=https://gamezone-worker.<sub>.workers.dev
FRONTEND_ORIGIN=https://gamezone.vercel.app
RESEND_API_KEY=re_...
RESEND_FROM=onboarding@resend.dev
RENDER_DEPLOY_HOOK=https://api.render.com/deploy/srv-...?key=...

## Configuración del Worker de notificaciones
- Configurar `RESEND_API_URL` y `RESEND_FROM` como variables del Worker para cada entorno.
- Configurar `RESEND_API_KEY` como secret con `npx wrangler secret put RESEND_API_KEY`; no guardarlo en el repositorio ni en variables públicas.
- Configurar `WORKER_URL` en el backend con la URL base del Worker desplegado.
- No guardar valores de producción en `wrangler.jsonc` ni compartir secretos en logs.

## Pasos
1. Neon: crear proyecto,