FROM maven:3.9-eclipse-temurin-17-alpine AS build
WORKDIR /workspace
COPY pom.xml .
COPY src ./src
RUN mvn -B -DskipTests package

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
RUN addgroup -S spring && adduser -S spring -G spring
COPY --from=build --chown=spring:spring /workspace/target/FitnessTracker-0.0.1-SNAPSHOT.war /app/app.war
USER spring:spring
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "/app/app.war"]
