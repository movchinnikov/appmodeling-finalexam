FROM maven:3.9.6-eclipse-temurin-21-alpine AS builder
WORKDIR /app
COPY pom.xml .
COPY identity-service/pom.xml identity-service/
COPY clinical-service/pom.xml clinical-service/
COPY scheduling-service/pom.xml scheduling-service/
COPY gateway-ui/pom.xml gateway-ui/
COPY clinical-service/src clinical-service/src
RUN mvn clean package -pl clinical-service -am -DskipTests

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=builder /app/clinical-service/target/*.jar app.jar
EXPOSE 19082
ENTRYPOINT ["java", "-jar", "app.jar"]
