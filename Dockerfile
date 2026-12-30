FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml ./
COPY src ./src
RUN mvn -q -DskipTests package

FROM eclipse-temurin:17-jre-jammy
WORKDIR /app
COPY --from=build /app/target/park-tracker-web.jar ./app.jar
RUN mkdir -p data/images
ENV PORT=8080
EXPOSE 8080
CMD ["java", "-jar", "app.jar"]
