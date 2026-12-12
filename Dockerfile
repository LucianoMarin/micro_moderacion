FROM maven:3.9-eclipse-temurin-17 AS build

WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN mvn -B -DskipTests package

FROM eclipse-temurin:17-jre

WORKDIR /app

COPY --from=build /app/target/*.jar app.jar


COPY Wallet_fullstackIII /app/wallet
ENV TNS_ADMIN=/app/wallet


EXPOSE 8081

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
