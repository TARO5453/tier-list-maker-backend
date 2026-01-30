# Build stage
FROM maven:3.9.6-eclipse-temurin-21 AS build
WORKDIR /app
# Copy everything from Dockerfile directory to /app.
COPY . .
# Clean target directory then package to get jar file
RUN mvn clean package -DskipTests

# Runtime stage
# Uses Alpine Linux with Java 21
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
# Copies jar file from build stage into final image and rename it to app.jar
COPY --from=build /app/target/*.jar app.jar
# Expose application port
EXPOSE 8080
# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]