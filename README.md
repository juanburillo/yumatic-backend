# SonarQube Setup & Usage

To generate a successful SonarQube report, follow these steps:

### 1. Build and Analyze the Project

```bash
mvn clean install
mvn clean verify sonar:sonar -Dsonar.token=<YOUR_SONAR_TOKEN>
```

Replace `<YOUR_SONAR_TOKEN>` with your personal SonarQube token.

### 2. View the Report

Open your browser and navigate to: [http://localhost:9000](http://localhost:9000).

---

### 🔐 Generating a SonarQube Token

1. Go to [http://localhost:9000](http://localhost:9000).
2. Log in with the default credentials:

   * **Username:** `admin`
   * **Password:** `Admin123987@`
   
     > ⚠️ **Important:** This default password must be changed in production environments.
3. Click your profile icon and go to **My Account**.
4. Open the **Security** tab.
5. Generate a new token with the type: **Global Analysis Token**.

---

# Docker Compose Instructions

To spin up all necessary services using Docker:

### 1. Start Docker

Ensure Docker Desktop is running.

### 2. Build and Start Containers

```bash
docker-compose up --build -d
```

This command will build the images (if necessary) and start all defined containers in detached mode.