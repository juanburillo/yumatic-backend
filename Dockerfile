# Build stage.
FROM maven:3.9-eclipse-temurin-17 AS build

# Create non-root user for build stage.
RUN groupadd -g 1001 maven && \
    useradd -r -u 1001 -g maven -s /sbin/nologin maven

WORKDIR /app

# Copy only pom.xml first for better layer caching.
COPY --chown=maven:maven pom.xml .

# Download dependencies (cached layer if pom.xml hasn't changed).
RUN mvn dependency:go-offline -B

# Copy source code.
COPY --chown=maven:maven src ./src

# Build application (skip tests in Docker build, run them in CI/CD).
RUN mvn clean package -DskipTests -B

# Final stage.
FROM eclipse-temurin:17-jre-jammy AS runtime

# Install runtime utilities used by the entrypoint and health check.
RUN apt-get update && \
    apt-get install -y --no-install-recommends curl dumb-init && \
    rm -rf /var/lib/apt/lists/*

# Create non-root user.
RUN groupadd -g 1001 spring && \
    useradd -r -u 1001 -g spring -s /sbin/nologin spring

WORKDIR /app

# Copy JAR file with proper ownership.
COPY --from=build --chown=spring:spring /app/target/*.jar app.jar

# Switch to non-root user.
USER spring:spring

# Use dumb-init and configure JVM for containers.
ENTRYPOINT ["dumb-init", "java", \
    "-XX:+UseContainerSupport", \
    "-Xms256m", \
    "-Xmx1152m", \
    "-XX:MaxMetaspaceSize=256m", \
    "-Djava.security.egd=file:/dev/./urandom", \
    "-jar", "/app/app.jar"]

# Health check.
HEALTHCHECK --interval=30s --timeout=3s --start-period=40s --retries=3 \
    CMD curl --fail --silent --show-error http://localhost:8080/actuator/health || exit 1
