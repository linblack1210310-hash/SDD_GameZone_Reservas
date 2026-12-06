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

## Pasos
1. Neon: crear proyecto,