# Dockerfile para Render - ShoeTrack Sprint 2
# Este archivo debe estar en la RAIZ del repositorio GitHub.
# En Render: Root Directory vacio, Dockerfile Path ./Dockerfile, Build Context .

FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /workspace

# El proyecto Java esta dentro de esta carpeta del repositorio:
COPY ShoeTrack_Sprint2_/pom.xml ./pom.xml
RUN mvn -B -q dependency:go-offline

COPY ShoeTrack_Sprint2_/src ./src
RUN mvn -B -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app

COPY --from=build /workspace/target/shoetrack-sprint2-1.0.0.jar /app/shoetrack.jar

# Escuchar desde fuera del contenedor y usar el puerto asignado por Render.
ENV SERVER_ADDRESS=0.0.0.0
ENV SPRING_PROFILES_ACTIVE=local

EXPOSE 8082
VOLUME ["/app/data"]

ENTRYPOINT ["java", "-jar", "/app/shoetrack.jar"]
