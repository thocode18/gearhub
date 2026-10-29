FROM maven:3.9.11-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml .
RUN mvn -B -ntp dependency:go-offline
COPY src src
RUN mvn -B -ntp -DskipTests package
FROM eclipse-temurin:21-jre-jammy
RUN groupadd --system gearhub && useradd --system --gid gearhub gearhub && mkdir -p /app /data/uploads && chown -R gearhub:gearhub /app /data
WORKDIR /app
COPY --from=build /build/target/gearhub-api-1.0.0-SNAPSHOT.jar app.jar
USER gearhub
EXPOSE 8080
ENTRYPOINT ["java","-XX:MaxRAMPercentage=75.0","-jar","app.jar"]
