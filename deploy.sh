#!/usr/bin/env bash
set -euo pipefail

echo "==> 1. Git + GitHub CLI"
[ -d .git ] || git init
git add .
git commit -m "deploy: $(date +%F_%H:%M)" || true
gh repo create gamezone-reservas --public --source=. --remote=origin --push 2>/dev/null || true
git push origin main

echo "==> 2. Worker Cloudflare"
(cd worker-notificaciones && npx wrangler deploy)

echo "==> 3. Frontend Vercel"
(cd frontend && vercel --prod --yes)

echo "==> 4. Backend Render (Deploy Hook)"
if [ -n "${RENDER_DEPLOY_HOOK:-}" ]; then
  curl -X POST "$RENDER_DEPLOY_HOOK"
else
  echo "Falta RENDER_DEPLOY_HOOK en .env"
fi

echo "==> Despliegue disparado. Verifica deploy.md para smoke test."