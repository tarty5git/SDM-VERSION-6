# Multi-stage Dockerfile for Software Development Document Environment

# Stage 1: Build the Maven application
FROM maven:3.9.6-eclipse-temurin-21-jammy AS builder
WORKDIR /app
COPY pom.xml .
# Prefetch dependencies
RUN mvn dependency:go-offline -B
COPY src ./src
RUN mvn clean package -DskipTests

# Stage 2: Final runner container
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app

# Install system dependencies (curl, ca-certificates)
RUN apt-get update && apt-get install -y --no-install-recommends \
    curl \
    ca-certificates \
    && rm -rf /var/lib/apt/lists/*

# Install kubectl
RUN curl -LO "https://dl.k8s.io/release/v1.29.2/bin/linux/amd64/kubectl" \
    && chmod +x kubectl \
    && mv kubectl /usr/local/bin/

# Install ArgoCD CLI
RUN curl -sSL -o argocd-linux-amd64 https://github.com/argoproj/argo-cd/releases/v2.10.4/download/argocd-linux-amd64 \
    && chmod +x argocd-linux-amd64 \
    && mv argocd-linux-amd64 /usr/local/bin/argocd

# Copy the built jar from Stage 1
COPY --from=builder /app/target/software-development-document-environment-*.jar app.jar

# Expose web port 8080
EXPOSE 8080

# Create uploads and polling directory
RUN mkdir -p /app/uploads/processed

# Run Spring Boot application
ENTRYPOINT ["java", "-jar", "app.jar"]
