# Plan 004 — Despliegue CLI y secretos

## Alcance
- Preparar despliegues del backend en Render, frontend en Vercel y Worker en Cloudflare, con Neon como base de datos y Resend para correo.
- Hacer que los scripts de despliegue validen sus requisitos y no creen repositorios públicos, creen commits ni suban cambios Git automáticamente.
- Documentar configuración, autenticación, variables, pasos y smoke tests sin incluir secretos.
- Añadir un proxy de Vercel para reenviar `/api/*` al backend usando `BACKEND_API_URL` configurada en el entorno de Vercel, sin codificar el host en el frontend.
- Alinear el `outputPath` de Angular con el `outputDirectory` de Vercel cuando el Root Directory del proyecto es `frontend`, y configurar una rewrite explícita para `/api/*`.
- Asegurar que el fallback SPA no coincida con rutas `/api/*` y que la función proxy transmita también el cuerpo de la respuesta upstream.
- Configurar explícitamente la URL y el remitente de Resend en Wrangler como variables no secretas, conservar `RESEND_API_KEY` como secret y mostrar el estado de notificación tanto al crear como al cancelar reservas.
- Evitar falsos positivos cuando el `WORKER_URL` de Render apunta a un endpoint ajeno: el Worker confirmará únicamente una respuesta válida de Resend y el backend exigirá una confirmación JSON específica.
- Usar los ejemplos del contrato compartido en las pruebas del backend y el Worker, comprobar la serialización exacta del DTO y rechazar campos no declarados por el contrato.
- Configurar CORS del backend para el origen del frontend y probar el origen permitido.
- No ejecutar despliegues reales ni enviar correos reales hasta que la persona propietaria apruebe este plan, confirme el entorno y disponga de las cuentas y credenciales requeridas.

## Prerrequisitos para despliegues reales

### Cuentas y accesos
- GitHub: acceso al repositorio `linblack1210310-hash/SDD_GameZone_Reservas`. La CLI `gh` solo es necesaria si se conserva alguna operación GitHub en el flujo; los scripts no deben crear un repositorio nuevo.
- Neon: proyecto PostgreSQL creado y una `DATABASE_URL` válida para el servicio de Render.
- Render: servicio web creado o permisos para crearlo/configurarlo; definir las variables de entorno del backend. El hook de despliegue se trata como secreto.
- Cloudflare: cuenta y permisos para desplegar Workers y gestionar secrets del Worker.
- Vercel: cuenta y permisos sobre el proyecto frontend.
- Resend: cuenta, API key y remitente/dominio habilitado para enviar los correos de prueba.

### CLI y herramientas locales
- Requeridas: Git, `curl`, Node.js 22, Java 21, `wrangler` y `vercel`.
- `gh` es requerido solo para operaciones GitHub que se decida conservar.
- Sesiones autenticadas en las CLIs que las requieran: `wrangler login` (o API token con permisos mínimos), `vercel login` y `gh auth login` si se usa `gh`.
- Las versiones y el estado de autenticación deben verificarse antes de iniciar los scripts. No instalar dependencias nuevas sin aprobación.

### Variables y secretos
- Backend en Render: `DATABASE_URL`, `WORKER_URL`, `FRONTEND_ORIGIN` y `RESEND_FROM`.
- Worker Cloudflare: `RESEND_API_URL` y `RESEND_FROM` como variables; `RESEND_API_KEY` como secret mediante Wrangler.
- Despliegue de Render desde la máquina local: `RENDER_DEPLOY_HOOK`, si se usa el hook en vez del despliegue por CLI.
- Configurar `FRONTEND_ORIGIN` con el dominio real de Vercel y `WORKER_URL` con la URL desplegada del Worker.
- `DATABASE_URL`, `RENDER_DEPLOY_HOOK` y `RESEND_API_KEY` son sensibles: no imprimirlos, registrarlos, añadirlos al repositorio ni incluir sus valores en documentación. `.env` no se carga automáticamente en PowerShell ni Bash; cualquier carga local debe ser explícita y mantener el archivo ignorado por Git.
- No hace falta guardar tokens de Vercel, Cloudflare o GitHub en archivos del repositorio cuando sus CLIs puedan autenticarse de forma interactiva.

## Implementación propuesta
1. Revisar `render.yaml` y la configuración existente del Worker; conservar secretos fuera de archivos versionados y alinear variables con el backend.
2. Ajustar `deploy.ps1` y `deploy.sh` para comprobar requisitos/configuración antes de desplegar y ejecutar los despliegues de Worker, frontend y backend sin operaciones Git implícitas.
3. Implementar el proxy de Vercel para `/api/*`, leer su destino desde `BACKEND_API_URL` y probar el reenvío de método, query, body y respuesta sin depender de servicios externos.
4. Configurar CORS del backend mediante `FRONTEND_ORIGIN` y añadir una prueba unitaria de origen permitido y otro origen no autorizado.
5. Completar `deploy.md` con prerrequisitos, autenticación, configuración de variables/secrets, orden de despliegue, recuperación ante fallos y smoke tests.
6. Ejecutar validaciones locales sin credenciales de producción; los despliegues reales y pruebas de correo se hacen solo tras aprobación explícita y con las cuentas configuradas.
7. Para el fallo reportado en Vercel, configurar y probar el output estático de Angular, excluir `/api/*` del fallback SPA y verificar cuerpo/status en la función proxy bajo Root Directory `frontend`.
8. Definir `RESEND_API_URL` y `RESEND_FROM` en `wrangler.jsonc`, sin guardar `RESEND_API_KEY`; probar `/notify` con fetch simulado y documentar la carga del secret y la verificación de entrega en Resend.
9. Presentar un estado explícito de correo aceptado/no enviado y el mensaje del backend tras crear o cancelar una reserva, con pruebas de ambos resultados en la interfaz.
10. Validar que el Worker recibe una respuesta válida de Resend antes de informar éxito y que el cliente del backend rechaza respuestas 2xx que no confirmen explícitamente la aceptación; no incluir modo mock en configuraciones de producción.
11. Sincronizar las pruebas de serialización del backend y validación del Worker con los ejemplos del contrato JSON compartido, y comprobar estrictamente los campos requeridos y adicionales.

## Pruebas
- Backend: prueba unitaria de CORS para el dominio permitido y un origen no permitido.
- Scripts: comprobación sintáctica/estructural de PowerShell y Bash, y pruebas de preflight que no invoquen servicios externos ni impriman secretos.
- Proxy Vercel: pruebas unitarias de destino configurado, método, query, payload, respuesta/error del backend y configuración ausente, usando fetch simulado.
- Vercel/Angular: validar que `outputDirectory` coincide con la ubicación efectiva de `index.html`, que la rewrite de `/api/*` precede al fallback SPA y que la función queda dentro del Root Directory.
- API en producción: probar localmente que las rutas API no coincidan con el fallback y que el proxy preserve el cuerpo JSON del backend y responda con error explícito ante fallos.
- Configuración: validar que `render.yaml` y la configuración del Worker solo contengan valores no secretos y que las variables requeridas estén documentadas.
- Resend: comprobar que Wrangler define el endpoint y remitente solicitados, que `RESEND_API_KEY` no figura en la configuración versionada y que los tests de `/notify` cubren aceptación, error del proveedor y configuración incompleta.
- Integración Worker/backend: verificar método y URL de Resend, remitente, autorización Bearer, rechazo de respuestas de proveedor no válidas y rechazo backend de respuestas Worker 2xx sin `enviado: true`.
- Contrato de notificación: validar ambos ejemplos de `contracts/worker-notify.json` en el Worker y comparar estrictamente el JSON emitido por el backend con esos mismos ejemplos.
- Interfaz: pruebas de componentes para los estados de correo aceptado y no enviado en creación y cancelación, además del mensaje devuelto por el backend.
- Secretos: revisar el estado del repositorio y el historial de cambios con una búsqueda de patrones de credenciales, sin mostrar valores sensibles en la salida.
- Smoke tests reales, después de aprobación: `GET /api/health`, carga del frontend, una reserva de prueba, correo de confirmación, cancelación, correo de cancelación y persistencia en Neon. Limpiar los datos de prueba si la aplicación lo permite.

## Criterio de finalización
- Pasan las pruebas locales pertinentes y quedan documentados los resultados.
- Los tres servicios responden en sus URL HTTPS reales, CORS permite el dominio configurado y el flujo de reserva/cancelación notifica correctamente.
- El proxy de Vercel dirige las rutas API al backend configurado y el flujo de reserva/cancelación del frontend funciona.
- La configuración de Resend está disponible en el Worker y la interfaz distingue el estado de notificación; la aceptación de Resend no se considera confirmación de entrega al buzón.
- No hay secretos en los archivos versionados ni en los cambios realizados.
