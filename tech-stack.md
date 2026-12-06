# Stack — GameZone Reservas

## Backend
- Java 21 (LTS)
- Spring Boot 3.4.x
- Spring Web, Spring Data JPA, Spring Validation
- Maven (wrapper `mvnw`, sin instalar Maven global)
- Puerto local: 8080

## Base de datos
- PostgreSQL en Neon (serverless, SSL obligatorio)
- Variable `DATABASE_URL` (formato `postgresql://user:pass@host/db?sslmode=require`)
- Hibernate `ddl-auto: update` para MVP (sin migraciones Flyway por tiempo)

## Frontend
- Angular 22 (standalone components, sin NgModules)
- TypeScript
- HttpClient de `@angular/common/http`
- CSS simple (modo oscuro básico gaming)
- Puerto local: 4200

## Serverless
- Cloudflare Worker en TypeScript
- `wrangler` 4.x
- API REST de Resend (`https://api.resend.com/emails`)
- Remitente demo: `onboarding@resend.dev` (o dominio verificado)
- Secret: `RESEND_API_KEY` (wrangler secret put)

## Despliegue (todo por CLI)
- Backend + BD: Render (Docker) + Neon (PostgreSQL), vía `render.yaml` + Deploy Hook con `curl`
- Frontend: Vercel CLI (`vercel --prod`)
- Worker: Wrangler CLI (`npx wrangler deploy`)
- Repo: GitHub CLI (`gh repo create` / `git push`)
- Orquestación: `deploy.ps1` (Windows) / `deploy.sh` (bash)

## Correo
- Resend (free tier 100 correos/día, suficiente para demo)
- HTML simple con datos de la reserva

## Pruebas
- Backend: JUnit 5 + Spring Boot Test + MockMvc + MockRestServiceServer
- Frontend: runner Vitest integrado en Angular CLI (`ng test`)
- Worker: Vitest

## Versiones verificadas en máquina
- Java 21.0.12, Node 22.23.1, npm 10.9.8, Angular CLI 22.1.2, Git 2.55.0
- Pendiente instalar: GitHub CLI (`winget install GitHub.cli`), Vercel CLI (`npm i -g vercel`), confirmar Wrangler