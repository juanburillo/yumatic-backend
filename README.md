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

Where `YOUR_USER`, `YOUR_PASSWORD` and `YOUR_DATABASE` must have the exact same values as
in the `application-dev.yml` file, which will be covered next.

If you need to reset the database volume, execute the following command:

```bash
docker-compose down -v
```

---

### 2. Create `application-dev.yml`

Create the file at `src/main/resources/application-dev.yml`. It is ignored by Git, so each developer
maintains their own local copy.

Values and keys must be hardcoded.

```yaml
spring:
  jpa:
    show-sql: true
  datasource:
    url: jdbc:postgresql://localhost:5432/YOUR_DATABASE
    username: YOUR_USER
    password: YOUR_PASSWORD
cors:
  allowed-origins:
    - http://localhost:3000
    - http://localhost:5173
server:
  error:
    include-message: always
ai:
  api:
    key: #
    model: #
jwt:
  secret: #
```

Values indicated with `#` must be filled with the appropriate data.

Generate a JWT secret with:

```bash
openssl rand -base64 32
```

If you don't have `openssl` installed, use the following command:

```bash
choco install openssl
```

---

### 3. Run the application

```bash
mvn spring-boot:run
```

The app will start on `http://localhost:8080` with the `dev` profile active.

---

## Running in Production (Docker)

### Prerequisites

- Docker Desktop
- `.env.prod` file (see `.env.template`)

### 1. Create `.env.prod`

Copy `.env.template` and fill in the values:

```bash
cp .env.template .env.prod
```

### 2. Start all containers

```bash
docker-compose --env-file .env.prod up -d
```

This starts the PostgreSQL database and the Spring Boot app. The app will be available on `http://localhost:8080`.

### 3. Stop containers

```bash
docker-compose down
```

To also delete the database volume:

```bash
docker-compose down -v
```