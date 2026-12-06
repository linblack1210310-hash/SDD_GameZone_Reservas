# GameZone Reservas — Despliegue por CLI (Windows PowerShell)
$ErrorActionPreference = "Stop"

Write-Host "==> 1. Git + GitHub CLI"
if (-not (Test-Path .git)) { git init }
git add .
git commit -m "deploy: $(Get-Date -Format 'yyyy-MM-dd HH:mm')" 2>$null
gh repo create gamezone-reservas --public --source=. --remote=origin --push 2>$null
git push origin main

Write-Host "==> 2. Worker Cloudflare"
Push-Location worker-notificaciones
npx wrangler deploy
Pop-Location

Write-Host "==> 3. Frontend Vercel"
Push-Location frontend
vercel --prod --yes
Pop-Location

Write-Host "==> 4. Backend Render (Deploy Hook)"
if ($env:RENDER_DEPLOY_HOOK) {
  curl.exe -X POST $env:RENDER_DEPLOY_HOOK
} else {
  Write-Host "Falta RENDER_DEPLOY_HOOK en .env"
}

Write-Host "==> Despliegue disparado. Verifica deploy.md para smoke test."