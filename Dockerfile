
# 1) Build stage
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app

# Copy build descriptors first for better layer caching
COPY pom.xml ./
COPY .mvn .mvn
COPY mvnw ./mvnw
RUN chmod +x mvnw

# Pre-fetch dependencies (improves build speed)
RUN ./mvnw -q -B -DskipTests dependency:go-offline

# Copy sources and build
COPY src ./src
RUN ./mvnw -q -B -DskipTests package

# 2) Runtime stage
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Leverage container memory limits
ENV JAVA_TOOL_OPTIONS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75"

# Copy the built artifact
COPY --from=build /app/target/order-service-0.0.1-SNAPSHOT.jar /app/app.jar

EXPOSE 8080

ENTRYPOINT ["java","-jar","/app/app.jar"]
