# ShoeTrack Sprint 2 - Render
# El repositorio tiene el código fuente dentro de ShoeTrack_Sprint2_/
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /workspace

COPY ShoeTrack_Sprint2_/pom.xml ./pom.xml
RUN mvn -B -q dependency:go-offline

COPY ShoeTrack_Sprint2_/src ./src
RUN mvn -B -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app

COPY --from=build /workspace/target/shoetrack-sprint2-1.0.0.jar /app/shoetrack.jar

# Render asigna PORT dinámicamente; Spring Boot lo lee desde application.properties.
ENV SERVER_ADDRESS=0.0.0.0
ENV SPRING_PROFILES_ACTIVE=local

EXPOSE 8082

# En Render el disco persistente debe montarse en /app/data si se desea conservar H2.
VOLUME ["/app/data"]

ENTRYPOINT ["java", "-jar", "/app/shoetrack.jar"]
