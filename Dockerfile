# --- Build stage ---
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

# --- Run stage ---
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar

# Render/Railway inject PORT at runtime; application.properties already
# reads it via ${PORT:8081}.
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
