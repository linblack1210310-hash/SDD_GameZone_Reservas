# Plan 004

## Infra
- render.yaml: servicio web Docker, env DATABASE_URL, WORKER_URL, FRONTEND_ORIGIN, RESEND_FROM.
- deploy.ps1: gh repo, vercel --prod, wrangler deploy, curl Deploy Hook Render.
- deploy.sh: equivalente bash.
- deploy.md: pasos, URLs, evidencias.

## Backend
- WebMvcConfigurer con CORS para FRONTEND_ORIGIN.
- Dockerfile ya creado en 000.

## Worker
- wrangler secret put RESEND_API_KEY.
- wrangler deploy.

## Verificación
- Smoke test 3 URLs + correo real + git log grep secretos.

## Pruebas
- CorsConfigTest (origen permitido).
- Smoke test manual documentado.