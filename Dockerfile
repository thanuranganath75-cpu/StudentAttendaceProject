# Build stage
FROM eclipse-temurin:25-jdk AS build

WORKDIR /app

# Copy the project files
COPY . .

# Give Maven wrapper permission and build the application
RUN chmod +x mvnw && ./mvnw -B clean package -DskipTests

# Run stage
FROM eclipse-temurin:25-jre

WORKDIR /app

# Copy the generated JAR file
COPY --from=build /app/target/*.jar app.jar

# Render application port
EXPOSE 8080

# Start the Spring Boot application
ENTRYPOINT ["sh", "-c", "java -XX:MaxRAMPercentage=75 -Dserver.port=${PORT:-8080} -jar app.jar"]