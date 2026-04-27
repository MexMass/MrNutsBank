FROM dhi.io/maven:3-jdk17-alpine3.22-dev AS build
WORKDIR /app
COPY . .
RUN mvn clean package -DskipTests

FROM dhi.io/eclipse-temurin:17-alpine3.23-dev AS run
WORKDIR /app
COPY --from=build /app/target/mrnutsbank-backend.jar mrnutsbank-backend.jar
EXPOSE 8080
ENTRYPOINT ["java", "-Dspring.profiles.active=docker", "-jar", "mrnutsbank-backend.jar"]