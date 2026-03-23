# Yumatic Backend

## Running Locally

### Prerequisites

- Java 17
- Maven
- Docker Desktop

---

### 1. Start the PostgreSQL container

```bash
docker run -d --name postgres-dev -e POSTGRES_USER=YOUR_USER -e POSTGRES_PASSWORD=YOUR_PASSWORD -e POSTGRES_DB=YOUR_DATABASE -p 5432:5432 postgres:16-alpine
```

Where `YOUR_USER`, `YOUR_PASSWORD` and `YOUR_DATABASE` must have the exact same values as in the `.env.dev` file, which will be covered next.

If you ever need to reset the database volume:

```bash
docker rm -f postgres-dev && docker volume prune
```

#### If you need a local SMTP server

```bash
docker run -d -p 1025:1025 -p 8025:8025 axllent/mailpit
```

---

### 2. Create `.env.dev`

Create the file at the root of the project using the `.env.template` file.
It is ignored by Git, so each developer maintains their own local copy.

Generate a JWT secret with:

```bash
openssl rand -base64 32
```

If you don't have `openssl` installed:

```bash
choco install openssl
```

---

### 4. Set `dev` as the active profile

**IntelliJ:** Go to `Run > Edit Configurations`, select your Spring Boot run config, and set the `Active profiles` field to `dev`.

**Maven (terminal):**

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

---

### 3. Run the application

```bash
mvn spring-boot:run
```

The app will start on `http://localhost:8080` with the `dev` profile active.

---

## Production Infrastructure

The backend runs on a **Hetzner CAX21 VPS** (ARM64, 4 vCPU, 8 GB RAM) with Docker Compose.

| Service | Details |
|---|---|
| Server | Hetzner CAX21 — Ubuntu 24.04 |
| Backend | Spring Boot app container |
| Database | PostgreSQL 16 container |
| Reverse proxy | Caddy 2 (automatic HTTPS via Let's Encrypt) |
| Registry | GitHub Container Registry (ghcr.io) — private |
| API domain | https://api.yumatic.app |

---

## Deploying

Deployments are fully automatic. Every push to `main` triggers the GitHub Actions workflow which:

1. Builds a `linux/arm64` Docker image
2. Pushes it to GitHub Container Registry
3. Copies `docker-compose.yml` and `Caddyfile` to the server
4. SSHs into the server, pulls the new image, and restarts the containers

```bash
git push origin main
# That's it — watch progress in GitHub → Actions tab
```

To deploy without code changes (e.g. after updating a server file manually), go to **GitHub → Actions → Build and Deploy → Run workflow**.

---

## Accessing the Server

```bash
ssh deploy@<SERVER_IP>
```

The `deploy` user has sudo access. All app files are in `/opt/yumatic/`.

---

## Environment Variables

All secrets live in `/opt/yumatic/.env` on the server. This file is never committed to Git.

To add or update an env var:

```bash
ssh deploy@<SERVER_IP>
nano /opt/yumatic/.env
```

After saving, restart the app container to apply the changes:

```bash
cd /opt/yumatic
docker compose up -d
```

> If you add a new env var, also add it to the `environment` section of `docker-compose.yml` and commit the change, otherwise it won't be passed to the container.

Current required variables:

```env
GITHUB_USERNAME=
FRONT_URL=
MAIL_FROM=

PGHOST=
PGPORT=
PGDATABASE=
PGUSER=
PGPASSWORD=

SMTP_HOST=
SMTP_PORT=
SMTP_USERNAME=
SMTP_PASSWORD=

OPENAI_API_KEY=

STRIPE_SECRET_KEY=
STRIPE_WEBHOOK_SECRET=
STRIPE_PRICE_ID_MONTHLY=
STRIPE_PRICE_ID_YEARLY=

JWT_SECRET=
```

---

## Managing Containers

```bash
cd /opt/yumatic

# Check status of all containers
docker compose ps

# View live logs
docker compose logs -f app
docker compose logs -f caddy
docker compose logs -f database

# Restart a specific container
docker compose restart app

# Restart all containers
docker compose up -d

# Stop everything
docker compose down

# Stop everything and delete the database volume (DESTRUCTIVE)
docker compose down -v
```

---

## Database

PostgreSQL runs inside the `database` container. It is not exposed to the internet — only the `app` container can reach it over the internal Docker network.

**Connect to the database interactively:**

```bash
docker exec -it database psql -U yumatic -d yumatic
```

**Run a one-off SQL command:**

```bash
docker exec database psql -U yumatic -d yumatic -c "SELECT count(*) FROM users;"
```

**Flyway migrations** run automatically on app startup. To add a migration, create a new file in `src/main/resources/db/migration/` following the `V{n}__{description}.sql` naming convention and push to `main`.

---

## Backups

A cron job runs every day at 3:00 AM and saves a compressed dump to `/opt/yumatic/backups/`. Backups older than 7 days are deleted automatically.

**Run a manual backup:**

```bash
/opt/yumatic/backup.sh
```

**List existing backups:**

```bash
ls -lh /opt/yumatic/backups
```

**Restore from a backup:**

```bash
gunzip -c /opt/yumatic/backups/db_YYYYMMDD_HHMMSS.sql.gz | docker exec -i database psql -U yumatic -d yumatic
```

**View backup logs:**

```bash
cat /var/log/yumatic-backup.log
```

---

## GitHub Actions Secrets

The deployment workflow requires these secrets set in **GitHub → Settings → Secrets and variables → Actions**:

| Secret | Description |
|---|---|
| `SERVER_HOST` | Hetzner server IPv4 address |
| `SERVER_SSH_KEY` | Private SSH key for the `deploy` user |

The `GITHUB_TOKEN` secret is provided automatically by GitHub — no action needed.

---

## Rotating Secrets

**GitHub PAT (used by the server to pull the private Docker image):**
The PAT expires periodically. When it does, deploys will fail with an authentication error on `docker compose pull`. To rotate it:
1. Go to GitHub → Settings → Developer settings → Personal access tokens → Tokens (classic)
2. Generate a new token with `read:packages` scope
3. On the server: `echo NEW_TOKEN | docker login ghcr.io -u YOUR_GITHUB_USERNAME --password-stdin`

**Stripe keys:** Update them in `/opt/yumatic/.env` on the server and run `docker compose up -d`. Also update the webhook endpoint URL in the Stripe Dashboard if the API domain ever changes.

**JWT secret:** Update in `/opt/yumatic/.env` and run `docker compose up -d`. Note: rotating the JWT secret will invalidate all existing user sessions.

---

## Renewing SSL

Caddy renews SSL certificates automatically. No action needed.

If you ever need to force a renewal:

```bash
docker compose restart caddy
```

---

## Scaling / Resizing the Server

If the server runs low on resources:

1. Go to Hetzner Console → Server → **Rescale**
2. Power off the server first: `sudo poweroff`
3. Select a larger plan (e.g. CAX31 — 8 vCPU, 16 GB RAM)
4. Power it back on

The server IP stays the same. No DNS changes needed.