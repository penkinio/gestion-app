FROM eclipse-temurin:21-jdk-alpine AS build
WORKDIR /workspace
COPY pom.xml .
COPY abonnement/service ./abonnement/service
RUN apk add --no-cache maven && mvn -B -f abonnement/service/pom.xml package -DskipTests

FROM eclipse-temurin:21-jre-alpine
LABEL service="abonnement"
RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring
COPY --from=build /workspace/abonnement/service/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java","-XX:+UseContainerSupport","-XX:MaxRAMPercentage=75.0","-jar","app.jar"]
