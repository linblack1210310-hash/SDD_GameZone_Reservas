#!/usr/bin/env bash
set -euo pipefail

require_command() {
  if ! command -v "$1" >/dev/null 2>&1; then
    printf 'No se encontró el comando requerido: %s\n' "$1" >&2
    exit 1
  fi
}

if [[ -z "${RENDER_DEPLOY_HOOK:-}" ]]; then
  echo "Falta RENDER_DEPLOY_HOOK en el entorno. Cárgalo de forma segura antes del despliegue." >&2
  exit 1
fi

require_command npx
require_command node
require_command vercel
require_command curl

node_version=$(node --version)
if [[ ! "$node_version" =~ ^v22\. ]]; then
  printf 'Se requiere Node.js 22; versión detectada: %s\n' "$node_version" >&2
  exit 1
fi

if [[ ! -f worker-notificaciones/package.json ]]; then
  echo "No se encontró worker-notificaciones/package.json." >&2
  exit 1
fi
if [[ ! -x worker-notificaciones/node_modules/.bin/wrangler ]]; then
  echo "Falta Wrangler local. Ejecuta npm ci en worker-notificaciones antes del despliegue." >&2
  exit 1
fi
if [[ ! -f frontend/.vercel/project.json ]]; then
  echo "El frontend no está vinculado a un proyecto Vercel. Ejecuta vercel link en frontend antes del despliegue." >&2
  exit 1
fi

echo "==> Cloudflare Worker"
(cd worker-notificaciones && npx --no-install wrangler deploy)

echo "==> Frontend Vercel"
(cd frontend && vercel --prod --yes)

echo "==> Backend Render (Deploy Hook)"
curl --fail --silent --show-error --output /dev/null --request POST "$RENDER_DEPLOY_HOOK"

echo "==> Despliegues solicitados. Verifica las URLs y smoke tests descritos en deploy.md."
