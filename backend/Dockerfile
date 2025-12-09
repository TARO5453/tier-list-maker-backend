# Use Maven to build
FROM maven:3.9.6-eclipse-temurin-21 AS build
WORKDIR /app
# Copy everything from Dockerfile directory to /app.
COPY . .
# Clean target directory then package to get jar file
RUN mvn clean package -DskipTests

# Run the application
# Uses Alpine Linux with Java 21
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
# Copies jar file in build stage into final image and rename it to app.jar
COPY --from=build /app/target/*.jar app.jar
# Inform docker that this container listens to port 8080
EXPOSE 8080
# Run cl command java -jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]