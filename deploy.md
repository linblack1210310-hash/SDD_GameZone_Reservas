# Despliegue de GameZone Reservas

Guía para desplegar backend (Render), frontend/proxy (Vercel) y Worker de notificaciones (Cloudflare), con Neon como base de datos y Resend para correo. Los scripts solo publican servicios: no crean repositorios, no hacen `git add`/commit/push y no cargan `.env` automáticamente.

## Cuentas y accesos necesarios

| Servicio | Cuenta/permisos |
| --- | --- |
| GitHub | Acceso al repositorio `linblack1210310-hash/SDD_GameZone_Reservas` y permiso normal para subir el commit que Render va a desplegar. |
| Neon | Proyecto PostgreSQL creado y acceso a la connection string del proyecto. |
| Render | Servicio web vinculado al repositorio, permiso para editar variables de entorno y crear/copiar su Deploy Hook. |
| Cloudflare | Cuenta con permisos de Workers deploy y secrets. |
| Vercel | Acceso al proyecto frontend existente y permiso de producción. |
| Resend | Cuenta, API key y remitente/dominio habilitado para los destinatarios de prueba/producción. |

No se necesita instalar una CLI de Render: el backend se dispara con un Deploy Hook. `gh` tampoco es usado por los scripts; Git con acceso al remoto de GitHub sí se necesita para publicar el commit que Render recogerá.

## Herramientas locales

- Node.js 22 y npm; `npx` viene con npm.
- Git y `curl` (`curl.exe` en Windows).
- CLI `vercel`, autenticada con `vercel login`.
- Wrangler del proyecto: ejecutar `npm ci` dentro de `worker-notificaciones`; autenticarse con `npx wrangler login`.
- Java 21 y el wrapper Maven (`backend/mvnw`) solo para pruebas/build local del backend; Render compila el Dockerfile con Java 21.
- Bash solo para `deploy.sh`; en Windows puede usarse Git Bash o WSL.
- `gh` es opcional, solo si se usa para consultar GitHub. No instalar otra CLI ni dependencia para este flujo.

Vincula el directorio frontend al proyecto Vercel existente antes del despliegue:

```powershell
Set-Location frontend
vercel login
vercel link
Set-Location ..
```

`vercel link` crea `frontend/.vercel/`; ese directorio se ignora en Git. Configura **Root Directory** como `frontend`. El [vercel.json](./frontend/vercel.json) fija `outputDirectory` en `dist/frontend/browser`, que coincide con el `outputPath` de Angular. La función proxy vive en `frontend/api/index.mjs`; la rewrite `/api/:path*` pasa sus rutas a esa función y el patrón negativo del fallback SPA excluye `/api/*`.

## Variables y secretos por plataforma

Configúralos en el servicio que los consume. No guardes valores reales en el repositorio ni los pegues en logs o capturas.

### Render — backend

En las variables de entorno del servicio Render, define:

| Variable | Valor |
| --- | --- |
| `DATABASE_URL` | Connection string de Neon con SSL habilitado (`sslmode=require`). Es un secreto. |
| `WORKER_URL` | URL base HTTPS del Worker desplegado; el backend agrega `/notify`. |
| `FRONTEND_ORIGIN` | Origen de Vercel (solo esquema y host, sin path), permitido por CORS. |
| `RESEND_FROM` | Remitente autorizado en Resend. |

El servicio se describe en `render.yaml`; los valores `sync: false` deben configurarse en Render. El Dockerfile compila y ejecuta con Java 21.

`WORKER_URL` debe ser el origen HTTPS del Worker real de Cloudflare, sin `/notify`, sin URL local y sin apuntar a Vercel. El backend exige que el Worker responda JSON con `enviado: true`; una respuesta HTTP 2xx genérica ya no se considera un correo aceptado.

### Vercel — frontend y proxy API

En las variables de entorno **Production** del proyecto frontend configura `BACKEND_API_URL` con el origen HTTPS del backend Render, sin path de API ni credenciales. El proxy `/api/*` lo lee en runtime y reenvía al backend. No se necesita una URL de backend embebida en el bundle Angular.

Al cambiar la variable, vuelve a desplegar el proyecto para que la función use la configuración nueva.

### Cloudflare — Worker

En el Worker `gamezone-worker-notificaciones`, configura:

- `RESEND_API_URL` como variable no secreta: `https://api.resend.com/emails`.
- `RESEND_FROM` como variable no secreta: `onboarding@resend.dev` (o un remitente de tu dominio verificado en Resend).
- `RESEND_API_KEY` como **secret**, nunca como variable pública ni en `wrangler.jsonc`.

Después de crear el Worker por primera vez, el secret se carga de forma interactiva desde `worker-notificaciones`:

```powershell
npx wrangler secret put RESEND_API_KEY
```

Introduce la API key solo en el prompt interactivo de Wrangler; no la añadas a los argumentos del comando. Si aún no existe el Worker, haz un primer `npx --no-install wrangler deploy`, configura sus variables/secrets y vuelve a desplegar para publicar una versión con la configuración completa. No envíes correos reales hasta verificar esa configuración.

Un HTTP 200 de Resend confirma que aceptó la solicitud, no que el mensaje llegó al buzón. Para diagnosticar un correo ausente, revisa el estado/evento del destinatario en Resend y confirma que el remitente esté autorizado para los destinatarios previstos. La interfaz distingue la aceptación del proveedor de un fallo de envío, pero no puede confirmar la entrega final.

### Máquina local — Deploy Hook de Render

El script requiere `RENDER_DEPLOY_HOOK` en el entorno del proceso. Obtén el hook en la configuración del servicio Render y trátalo como credencial: quien lo tenga puede disparar despliegues. `.env` está ignorado por Git, pero ninguno de los scripts lo carga automáticamente; expórtalo a la sesión sin imprimir el valor. No lo incluyas como argumento literal en comandos guardados en el historial.

## Orden de preparación y despliegue

1. Crea/configura Neon, Render, Cloudflare, Vercel y Resend. Verifica que `render.yaml` y el proyecto Vercel apuntan a las cuentas/proyectos correctos.
2. Sube por el flujo Git habitual el commit aprobado que Render debe desplegar. El Deploy Hook despliega el último commit de la rama conectada; no publica cambios locales.
3. Configura las variables de Render y Vercel indicadas arriba. La variable `BACKEND_API_URL` debe apuntar al mismo backend configurado en Render.
4. Instala la dependencia ya declarada del Worker y autentica las CLIs:

   ```powershell
   Set-Location worker-notificaciones
   npm ci
   npx wrangler login
   Set-Location ..
   vercel login
   ```

5. Si es el primer despliegue del Worker, publícalo una vez, configura sus variables y secret como se indicó y vuelve a publicarlo. Confirma la configuración en Cloudflare antes del smoke test.
6. Desde la raíz del repositorio, exporta `RENDER_DEPLOY_HOOK` sin mostrarlo y ejecuta **una** opción:

   ```powershell
   .\deploy.ps1
   ```

   ```bash
   bash ./deploy.sh
   ```

   El script hace preflight y luego despliega Worker, frontend y finalmente dispara el Deploy Hook de Render. No confirma autenticación con llamadas previas a proveedores; si una CLI no está autenticada, detente, inicia sesión y corrige el problema antes de repetir. Si una etapa falla, las anteriores pueden ya estar publicadas: revisa sus estados antes de reintentar.

## Preflight del script

Antes de ejecutar cambios, ambos scripts comprueban `RENDER_DEPLOY_HOOK`, Node.js 22, disponibilidad de Wrangler local, Vercel vinculado y comandos necesarios. En Windows se usa `curl.exe`. Si falta Wrangler, ejecuta `npm ci` en `worker-notificaciones`; si Vercel no está vinculado, ejecuta `vercel link` desde `frontend`.

Los scripts no modifican el remoto Git ni crean un proyecto nuevo. El cambio de `RESEND_API_KEY` se hace por separado con `wrangler secret put`; nunca se pasa la key al script.

## Pruebas y smoke test

### Validación local

Desde la raíz:

```powershell
Set-Location backend
.\mvnw.cmd -Dtest=HealthControllerTest test
Set-Location ..\frontend
npm run test:proxy
npm run build
Set-Location ..
bash -n deploy.sh
```

La prueba CORS verifica el origen configurado y rechaza otro origen. Las pruebas del proxy usan `fetch` simulado y no hacen llamadas al backend remoto.

### Después del despliegue real

1. Comprueba `GET https://<backend>/api/health` directamente y `GET https://<frontend>/api/health` a través del proxy Vercel; ambas respuestas deben indicar `status: ok`.
2. Abre el frontend y crea una reserva de prueba desde la interfaz; confirma que el backend la guarda en Neon y que el correo de confirmación llega.
3. Cancela esa reserva; confirma que el estado cambia en Neon y que llega el correo de cancelación.
4. Revisa logs de Render, Vercel, Cloudflare y Resend sin copiar valores secretos. Elimina los datos de prueba si la aplicación lo permite.
5. Si falla el correo, confirma `WORKER_URL`, `RESEND_API_URL`, `RESEND_FROM` y el secret `RESEND_API_KEY` en sus plataformas; no imprimas ni envíes la key para diagnosticar.

Comprueba también los cambios y el historial de credenciales localmente usando una búsqueda que solo reporte si hay coincidencias, no las líneas ni los valores. Los valores ficticios de `.env.example` no son credenciales reales.
