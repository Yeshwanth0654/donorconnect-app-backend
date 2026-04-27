FROM eclipse-temurin:17-jdk AS build
WORKDIR /app

COPY . .
RUN chmod +x mvnw
RUN ./mvnw -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app

COPY --from=build /app/target/donarconnect-0.0.1-SNAPSHOT.jar app.jar

ENV PORT=8081
EXPOSE 8081

CMD ["java", "-jar", "app.jar"]
