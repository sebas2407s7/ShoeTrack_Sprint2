
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /workspace

COPY pom.xml .
RUN mvn -B -q dependency:go-offline

COPY src ./src
RUN mvn -B -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app

COPY --from=build /workspace/target/shoetrack-sprint2-1.0.0.jar /app/shoetrack.jar

ENV SERVER_ADDRESS=0.0.0.0
ENV SPRING_PROFILES_ACTIVE=local

EXPOSE 8082

ENTRYPOINT ["java", "-jar", "/app/shoetrack.jar"]
