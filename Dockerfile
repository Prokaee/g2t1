FROM openjdk:21-jdk

# Set the working directory in the container
WORKDIR /app

# Copy the WAR file into the container
COPY target/skeleton-2.0.war skeleton-2.0.war

# Expose port 8080
EXPOSE 8080

# Run the WAR file with Spring Boot
ENTRYPOINT ["java", "-jar", "/app/skeleton-2.0.war"]