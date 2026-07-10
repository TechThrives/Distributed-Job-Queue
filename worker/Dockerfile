# Build stage
FROM maven:3.9.12-amazoncorretto-25-al2023 AS build

WORKDIR /app

# Copy parent POM + all module POMs (needed for Maven reactor to resolve)
COPY pom.xml ./
COPY common/pom.xml ./common/
COPY api/pom.xml ./api/
COPY worker/pom.xml ./worker/

# Download dependencies
RUN mvn dependency:go-offline -B

# Copy all source code
COPY common/src ./common/src
COPY worker/src ./worker/src

# Build only the worker module
RUN mvn package -DskipTests -B -pl worker -am

# Runtime stage
FROM amazoncorretto:25-alpine

WORKDIR /app

# Copy built jar
COPY --from=build /app/worker/target/*.jar app.jar

# Worker doesn't serve HTTP on a fixed port
# No EXPOSE needed — health checks use Actuator on ephemeral port
# Start the application
ENTRYPOINT ["java","-XX:+UseContainerSupport","-XX:MaxRAMPercentage=70.0","-jar","app.jar"]
