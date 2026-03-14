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

---

### 2. Create `.env.dev`

Create the file at the root of the project using the `.env.template` file.
It is ignored by Git, so each developer maintains their own local copy.

```properties
PGHOST=localhost
PGPORT=5432
PGDATABASE=YOUR_DATABASE
PGUSER=YOUR_USER
PGPASSWORD=YOUR_PASSWORD
OPENAI_API_KEY=
JWT_SECRET=
```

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