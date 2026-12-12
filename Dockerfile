# ---- Stage 1: build the application ----
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Download dependencies first, so Docker can cache them
COPY pom.xml .
RUN mvn -B dependency:go-offline

# Then copy the code and build the jar
COPY src ./src
RUN mvn -B package -DskipTests

# ---- Stage 2: run the application ----
FROM eclipse-temurin:21-jre
WORKDIR /app

# Run as a normal user, not as root
RUN groupadd --system spring && useradd --system --gid spring spring
USER spring

COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]