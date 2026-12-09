# Tasks 004 — Despliegue CLI y secretos

- [x] T1: Revisar y alinear `render.yaml` y la configuración del Worker con las variables requeridas, asegurando que no incluyan secretos. Prueba: inspección/validación de configuración y verificación de nombres contra el plan.
- [x] T2: Endurecer `deploy.ps1` y `deploy.sh`: validar herramientas y variables necesarias antes de actuar, quitar creación de repositorio/commit/`git add`/push automáticos e ignorar la metadata local de Vercel. Prueba: análisis sintáctico, preflight sin llamadas externas y `git check-ignore` para `.vercel/`.
- [x] T3: Configurar CORS del backend a partir de `FRONTEND_ORIGIN`. Prueba: test unitario para origen permitido y origen ajeno.
- [x] T4: Implementar un proxy de Vercel para `/api/*` que use `BACKEND_API_URL`. Prueba: tests unitarios con fetch simulado para método, query, body, respuesta y errores/configuración ausente.
- [x] T5: Completar `deploy.md` con cuentas, CLIs, autenticación, permisos, variables y secretos, incluyendo `BACKEND_API_URL` en Vercel, orden de despliegue, pasos de verificación y manejo de errores. Prueba: cotejar los requisitos documentados con scripts y configuraciones.
- [x] T6: Ejecutar las pruebas locales pertinentes y comprobar que el diff y los archivos versionados no contienen secretos. Prueba: comandos de pruebas documentados y búsqueda de patrones de credenciales sin revelar valores.
- [ ] T7: Con aprobación explícita para el despliegue real y las credenciales configuradas, desplegar Worker, frontend y backend en sus cuentas previstas. Prueba: cada servicio queda publicado en HTTPS; registrar solo URLs públicas e identificadores no sensibles.
- [ ] T8: Con aprobación para pruebas externas, ejecutar smoke test de salud, frontend, reserva, correo de confirmación, cancelación, correo de cancelación y persistencia en Neon. Prueba: verificar cada resultado y limpiar datos de prueba cuando sea posible.
- [ ] T9: Verificar los criterios de aceptación de la spec 004, registrar evidencias sin secretos y actualizar las casillas solo después de que pasen sus pruebas.
