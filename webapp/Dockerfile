# Stage 1: Build the WAR
FROM maven:3.9-eclipse-temurin-21 AS builder
WORKDIR /app
COPY . .
RUN mvn clean package -DskipTests

# Stage 2: Run the WAR
FROM openjdk:21-jdk
ARG UID=1000
ARG GID=1000
RUN groupadd -g $GID appgroup && \
    useradd -m -u $UID -g appgroup appuser
WORKDIR /app
COPY --from=builder /app/target/skeleton-2.0.war skeleton-2.0.war
USER appuser
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "skeleton-2.0.war"]

