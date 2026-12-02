# ShoeTrack - Sprint 2
# Construcción multi-etapa: compila con Maven y ejecuta con Java 21.

FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /workspace

COPY pom.xml .
RUN mvn -B -q dependency:go-offline

COPY src ./src
RUN mvn -B -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app

COPY --from=build /workspace/target/shoetrack-sprint2-1.0.0.jar /app/shoetrack.jar

# La aplicación debe escuchar en todas las interfaces dentro del contenedor.
ENV SERVER_ADDRESS=0.0.0.0
ENV PORT=8082
ENV SPRING_PROFILES_ACTIVE=local

EXPOSE 8082

# H2 guarda los datos en /app/data; montar un volumen para conservarlos.
VOLUME ["/app/data"]

ENTRYPOINT ["java", "-jar", "/app/shoetrack.jar"]
