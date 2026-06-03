# --- Etapa de construccion ---
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
# Se copian primero los descriptores para aprovechar la cache de dependencias.
COPY pom.xml .
COPY .mvn .mvn
COPY mvnw .
RUN mvn -q -B dependency:go-offline
COPY src src
RUN mvn -q -B -DskipTests package

# --- Etapa de ejecucion ---
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
