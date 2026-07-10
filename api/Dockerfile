# Build stage
FROM maven:3.9.12-amazoncorretto-25-al2023 AS build

WORKDIR /app

# Copy parent POM + all module POMs
COPY pom.xml ./
COPY common/pom.xml ./common/
COPY api/pom.xml ./api/
COPY worker/pom.xml ./worker/

# Download dependencies
RUN mvn dependency:go-offline -B

# Copy all source code
COPY common/src ./common/src
COPY api/src ./api/src

# Build only the api module
RUN mvn package -DskipTests -B -pl api -am

# Runtime stage
FROM amazoncorretto:25-alpine

WORKDIR /app

# Copy built jar
COPY --from=build /app/api/target/*.jar app.jar

# Expose port
EXPOSE 8080

# Start the application
ENTRYPOINT ["java","-XX:+UseContainerSupport","-XX:MaxRAMPercentage=70.0","-jar","app.jar"]
