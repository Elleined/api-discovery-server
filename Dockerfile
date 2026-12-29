FROM eclipse-temurin:25-jre-alpine
RUN apk add --no-cache tzdata
WORKDIR /app
COPY build/libs/api-discovery-server.jar ./api-discovery-server.jar
ENTRYPOINT ["java", "-jar", "api-discovery-server.jar"]
