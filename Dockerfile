# Build stage.
FROM maven:3.9.4-eclipse-temurin-17-alpine AS builder

# Create non-root user for build stage.
RUN addgroup -g 1001 -S maven && \
    adduser -S -D -H -u 1001 -s /sbin/nologin maven maven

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
FROM eclipse-temurin:17-jre-alpine AS runtime

# Install dumb-init for proper signal handling.
RUN apk add --no-cache dumb-init

# Create non-root user.
RUN addgroup -g 1001 -S spring && \
    adduser -S -D -H -u 1001 -s /sbin/nologin spring spring

WORKDIR /app

# Copy JAR file with proper ownership.
COPY --from=build --chown=spring:spring /app/target/*.jar app.jar

# Switch to non-root user.
USER spring:spring

# Use dumb-init and configure JVM for containers.
ENTRYPOINT ["dumb-init", "java", \
    "-XX:+UseContainerSupport", \
    "-XX:MaxRAMPercentage=75.0", \
    "-Djava.security.egd=file:/dev/./urandom", \
    "-jar", "/app/app.jar"]

# Health check.
HEALTHCHECK --interval=30s --timeout=3s --start-period=40s --retries=3 \
    CMD wget --no-verbose --tries=1 --spider http://localhost:8080/actuator/health || exit 1