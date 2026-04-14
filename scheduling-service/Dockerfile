FROM maven:3.9.6-eclipse-temurin-21-alpine AS builder
WORKDIR /app
COPY pom.xml .
COPY identity-service/pom.xml identity-service/
COPY clinical-service/pom.xml clinical-service/
COPY scheduling-service/pom.xml scheduling-service/
COPY gateway-ui/pom.xml gateway-ui/
COPY scheduling-service/src scheduling-service/src
RUN mvn clean package -pl scheduling-service -am -DskipTests

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=builder /app/scheduling-service/target/*.jar app.jar
EXPOSE 19083
ENTRYPOINT ["java", "-jar", "app.jar"]
