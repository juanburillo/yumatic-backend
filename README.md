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

## Production on OVHcloud

Production runs on an OVHcloud VPS with Ubuntu 24.04 LTS and Docker Compose. The backend image is built for `linux/amd64` and stored privately in GitHub Container Registry (GHCR). PostgreSQL is reachable only on the internal Compose network, while Caddy exposes ports 80 and 443.

Every push to `main`, or an explicitly started `workflow_dispatch`, runs the tests and publishes exactly one immutable image tag: the full Git commit SHA. Deployments are serialized. The workflow copies `docker-compose.yml`, `Caddyfile`, `.env.template`, and `scripts/` to `/opt/yumatic`, updates only `IMAGE_TAG` in the server-side `.env`, and waits for the Compose health checks. On failure it prints the last 200 log lines and rolls back to the previous valid SHA when one exists.

### One-time VPS bootstrap

These steps are manual and must be completed before running the deployment workflow for the first time. Use placeholders for hostnames, addresses, usernames, and credentials; never commit their real values.

1. Update Ubuntu, enable unattended security updates, and install Docker Engine plus the Compose plugin from Docker's official Ubuntu repository.
2. Create a non-root `deploy` user, install a dedicated SSH public key in `/home/deploy/.ssh/authorized_keys`, and grant only the sudo/docker access required for operations.
3. Confirm key-based access in a second SSH session before disabling password authentication and remote root login in SSH.
4. Create the deployment directory:

   ```bash
   sudo install -d -m 0755 -o deploy -g deploy /opt/yumatic
   ```

5. Configure both the OVHcloud network firewall and the host firewall. Allow TCP 80 and 443 from the Internet. Allow the SSH port only from known administrator CIDRs where practical. Deny other unsolicited inbound traffic. Do not expose TCP 5432.
6. Verify Docker and Compose as `deploy`:

   ```bash
   docker version
   docker compose version
   ```

### GHCR access from the VPS

Create a new GitHub personal access token for the account that can read the private package. Give it package read access only (`read:packages` for a classic PAT), authorize organization SSO if applicable, and set an expiry/rotation reminder. Enter it interactively so it is not stored in shell history:

```bash
read -rsp 'GHCR token: ' GHCR_TOKEN && echo
printf '%s' "$GHCR_TOKEN" | docker login ghcr.io -u '<GHCR_USERNAME>' --password-stdin
unset GHCR_TOKEN
```

This PAT belongs only in Docker's credential store on the VPS. It is not a GitHub Actions secret and must not be written to `.env`.

### Production `.env`

Create `/opt/yumatic/.env` using the repository's `.env.template` as the checklist. The real file is never copied by CI and must be owned by `deploy` with mode `600`:

```bash
install -m 600 /dev/null /opt/yumatic/.env
editor /opt/yumatic/.env
chmod 600 /opt/yumatic/.env
```

Set `GITHUB_USERNAME` to the lowercase GHCR image owner. Leave `IMAGE_TAG` empty before the first workflow run; the workflow writes the deployed commit SHA. Set `PGHOST=database` and `PGPORT=5432`. Generate fresh database, SMTP, OpenAI, Stripe, and JWT credentials; `JWT_SECRET` must contain at least 32 random bytes (Base64 is suitable). Do not copy unknown credentials from the lost server.

Required runtime variables are:

```env
GITHUB_USERNAME=
IMAGE_TAG=
FRONT_URL=
MAIL_FROM=
PGHOST=database
PGPORT=5432
PGDATABASE=
PGUSER=
PGPASSWORD=
SMTP_HOST=
SMTP_PORT=
SMTP_USERNAME=
SMTP_PASSWORD=
OPENAI_API_KEY=
OPENAI_MODEL=
STRIPE_SECRET_KEY=
STRIPE_WEBHOOK_SECRET=
STRIPE_PRICE_ID_MONTHLY=
STRIPE_PRICE_ID_YEARLY=
JWT_SECRET=
```

`OPENAI_MODEL` must be set to the model validated for production before deployment. The application container uses `Europe/Madrid` so the free daily generation allowance follows the Spanish civil day.

Verification links expire after 24 hours and password-reset links after 1 hour. Clients can request another verification message with `POST /api/auth/resend-verification?email=...`; the response does not reveal whether the account exists. Login, registration, password recovery, verification resend, and recipe generation are rate-limited per client address.

### GitHub Actions secrets

Configure exactly these repository secrets under **GitHub → Settings → Secrets and variables → Actions**:

| Secret | Purpose |
|---|---|
| `SERVER_HOST` | OVH VPS hostname or IP address used only by SSH/SCP |
| `SERVER_SSH_KEY` | Private half of the dedicated SSH key authorized for `deploy` |

No other user-created GitHub Actions secret is required. `GITHUB_TOKEN` is supplied automatically and is limited by the workflow to `contents: read` and `packages: write`. Application/runtime secrets remain only in `/opt/yumatic/.env`.

### Controlled first deployment

1. Confirm `/opt/yumatic/.env` exists, has mode `600`, contains all runtime values, and has an empty `IMAGE_TAG`.
2. Confirm `docker login ghcr.io` succeeded and the GitHub account can read the package.
3. Add `SERVER_HOST` and `SERVER_SSH_KEY` in GitHub Actions secrets.
4. In **GitHub → Actions → Build and Deploy**, choose **Run workflow** on `main`. This is the first controlled deployment; do not run `docker compose up` with an ad-hoc or mutable image tag.
5. Review the workflow output. It must finish with all services healthy. A first deployment cannot roll back because no earlier SHA exists, so resolve any reported logs and rerun the workflow.
6. On the VPS, verify the deployed SHA and container health:

   ```bash
   cd /opt/yumatic
   grep '^IMAGE_TAG=' .env
   docker compose --env-file .env ps
   docker compose --env-file .env logs --tail=200 app
   ```

7. Before changing DNS, validate locally from the VPS that the app container is healthy and confirm that PostgreSQL has no published host port. After DNS points to OVH and ports 80/443 are reachable, verify `https://api.yumatic.app/actuator/health` returns `UP`.

Subsequent pushes to `main` deploy automatically. The concurrency group queues a newer run instead of overlapping an active production deployment.

### Operations

Run Compose commands from `/opt/yumatic` and always load the production environment file:

```bash
docker compose --env-file .env ps
docker compose --env-file .env logs -f app
docker compose --env-file .env logs -f caddy
docker compose --env-file .env logs -f database
```

Flyway migrations run automatically when the application starts. Caddy obtains and renews TLS certificates automatically once DNS and ports 80/443 are correct.

The versioned backup and restore scripts are copied to `/opt/yumatic/scripts` on every deployment. They require an external `rclone` destination; installation, scheduling, exit codes, retention, and restore testing are documented in [`scripts/README.md`](scripts/README.md). Do not claim a backup is working until a dump has been restored successfully in an isolated environment.

To rotate runtime credentials, edit `/opt/yumatic/.env` on the VPS and start a controlled redeploy. Rotating `JWT_SECRET` invalidates all existing sessions. To rotate the GHCR PAT, repeat the interactive `docker login` procedure with a new read-only token and revoke the old one.
