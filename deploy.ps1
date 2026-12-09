$ErrorActionPreference = "Stop"

function Assert-Command {
  param([string]$Name)

  if (-not (Get-Command $Name -ErrorAction SilentlyContinue)) {
    throw "No se encontró el comando requerido: $Name"
  }
}

function Invoke-Checked {
  param(
    [string]$File,
    [string[]]$Arguments
  )

  & $File @Arguments
  if ($LASTEXITCODE -ne 0) {
    throw "$File terminó con código $LASTEXITCODE."
  }
}

if ([string]::IsNullOrWhiteSpace($env:RENDER_DEPLOY_HOOK)) {
  throw "Falta RENDER_DEPLOY_HOOK en el entorno. Cárgalo de forma segura antes del despliegue."
}

Assert-Command "npx"
Assert-Command "node"
Assert-Command "vercel"
Assert-Command "curl.exe"

$nodeVersion = & node --version
if ($LASTEXITCODE -ne 0 -or $nodeVersion -notmatch "^v22\.") {
  throw "Se requiere Node.js 22; versión detectada: $nodeVersion"
}

if (-not (Test-Path "worker-notificaciones\package.json")) {
  throw "No se encontró worker-notificaciones\package.json."
}
if (-not (Test-Path "worker-notificaciones\node_modules\.bin\wrangler.cmd")) {
  throw "Falta Wrangler local. Ejecuta npm ci en worker-notificaciones antes del despliegue."
}
if (-not (Test-Path "frontend\.vercel\project.json")) {
  throw "El frontend no está vinculado a un proyecto Vercel. Ejecuta vercel link en frontend antes del despliegue."
}

Write-Host "==> Cloudflare Worker"
Push-Location worker-notificaciones
try {
  Invoke-Checked "npx" @("--no-install", "wrangler", "deploy")
} finally {
  Pop-Location
}

Write-Host "==> Frontend Vercel"
Push-Location frontend
try {
  Invoke-Checked "vercel" @("--prod", "--yes")
} finally {
  Pop-Location
}

Write-Host "==> Backend Render (Deploy Hook)"
Invoke-Checked "curl.exe" @("--fail", "--silent", "--show-error", "--output", "NUL", "--request", "POST", $env:RENDER_DEPLOY_HOOK)

Write-Host "==> Despliegues solicitados. Verifica las URLs y smoke tests descritos en deploy.md."
