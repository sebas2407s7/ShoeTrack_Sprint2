# ShoeTrack Sprint 2 - Render
# IMPORTANTE: mantener Root Directory de Render VACIO.
# El codigo fuente esta dentro de la carpeta ShoeTrack_Sprint2_ en la raiz del repositorio.

FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /workspace

COPY ShoeTrack_Sprint2_/pom.xml ./pom.xml
RUN mvn -B -q dependency:go-offline

COPY ShoeTrack_Sprint2_/src ./src
RUN mvn -B -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app

COPY --from=build /workspace/target/shoetrack-sprint2-1.0.0.jar /app/shoetrack.jar

# Render proporciona PORT automaticamente. Spring Boot lo lee desde application.properties.
ENV SERVER_ADDRESS=0.0.0.0
ENV SPRING_PROFILES_ACTIVE=local

EXPOSE 8082
VOLUME ["/app/data"]

ENTRYPOINT ["java", "-jar", "/app/shoetrack.jar"]
