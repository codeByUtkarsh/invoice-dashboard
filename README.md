# Invoice Dashboard (demo)

A small invoicing dashboard with made-up data: role-based login, searchable invoices, revenue summaries and an audit log.

**Live demo:** https://invoice-dashboard-khaki.vercel.app (click **Explore as demo viewer**; the first load after a quiet spell can take about a minute).

**Stack:** Next.js, Tailwind CSS, Spring Boot, MySQL (the live demo runs on PostgreSQL).

![Overview](screenshots/1-overview.jpg)

## Run without MySQL (quickest)

Needs Java 21, Maven and Node.

```bash
cd backend && mvn spring-boot:run -Dspring-boot.run.profiles=h2
```

```bash
cd frontend && npm install && npm run dev
```

Open http://localhost:3000 and choose "Explore as demo viewer". In this local mode the admin login is `admin`, with the password in `backend/src/main/resources/application-h2.yml`.

## Run with MySQL

Checked against MySQL 8.4.13.

Copy `.env.example` to `.env`, set your own values, then:

```bash
docker compose up -d
```

```bash
cd backend && set -a && . ../.env && set +a && mvn spring-boot:run
```

Start the frontend as above.

## Test

```bash
cd backend && mvn test
```

The tests use the in-memory H2 database. They cover login, role permissions, validation, the audit log, stale edits and the overdue filter.

## Design notes

- "Overdue" is worked out from the due date, so it never goes stale in the database.
- Edits carry a version number; saving over someone else's change returns a conflict.
- The browser calls only the Next.js app, which forwards `/api` to Spring Boot.

## Before putting it online

- Set `ADMIN_PASSWORD` and `JWT_SECRET`, and do not use the `h2` profile.
- Set `API_URL` to the backend address **before** `npm run build`.
- There is no login rate limiting. Add it at the host or in the app.
- The token is kept in `sessionStorage`. For real customer data, use an httpOnly cookie.
- The demo viewer login is public on purpose and cannot write.

## Deploy (Supabase, Render, Vercel)

The hosted setup uses Postgres on Supabase, the API on Render and the web app on Vercel. Tested locally against Postgres 16.

1. **Supabase:** create a project and save the database password. Under **Connect**, copy the **Session pooler** details (the direct connection is IPv6 only on the free plan).
2. **Render:** choose **New > Blueprint** and pick this repository. It reads `render.yaml` and asks for:
   - `DB_URL`: `jdbc:postgresql://<pooler-host>:5432/postgres?sslmode=require`
   - `DB_USER`: `postgres.<project-ref>`
   - `DB_PASSWORD`: the Supabase database password
   - `ADMIN_PASSWORD`: a new long password
3. **Vercel:** import this repository, set **Root Directory** to `frontend`, and add `API_URL` with the Render address (no trailing slash).

The tables and demo data are created on first start. A free Render service sleeps when idle, so the first request after a break takes about a minute.
