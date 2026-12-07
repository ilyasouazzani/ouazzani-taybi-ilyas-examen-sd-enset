FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /src
COPY . .
ARG SERVICE
RUN mvn -B -ntp -pl "${SERVICE}" -am package
RUN cp "${SERVICE}/target/${SERVICE}-1.0.0.jar" /service.jar

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /service.jar /app/service.jar
ENTRYPOINT ["java", "-jar", "/app/service.jar"]
