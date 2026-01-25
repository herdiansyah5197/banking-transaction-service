# ===== Build stage =====
FROM maven:3.9.6-eclipse-temurin-21 AS build
WORKDIR /build

COPY pom.xml .
RUN mvn dependency:go-offline

COPY src ./src
RUN mvn clean package -DskipTests


# ===== Runtime stage =====
FROM eclipse-temurin:21-jdk-alpine
WORKDIR /app

COPY --from=build /build/target/banking-transaction-service-0.0.1-SNAPSHOT.jar app.jar

# ===== ENVIRONMENT =====
ENV SPRING_PROFILES_ACTIVE=dev
ENV SERVER_SERVLET_CONTEXT_PATH=/api/transactionservice
ENV URL_CORE=http://banking-core-simulation:8080/api/core-simulation/v1/gateway

# PORT DI DALAM CONTAINER
EXPOSE 8084

ENTRYPOINT ["java","-jar","app.jar"]
