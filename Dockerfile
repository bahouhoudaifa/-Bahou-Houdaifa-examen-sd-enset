FROM maven:3.9-eclipse-temurin-17 AS build
ARG MODULE
WORKDIR /build
COPY . .
RUN mvn -B -pl "${MODULE}" -am -DskipTests package && cp "${MODULE}/target/${MODULE}-1.0.0.jar" /service.jar
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /service.jar .
ENTRYPOINT ["java","-jar","service.jar"]
