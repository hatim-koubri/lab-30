FROM eclipse-temurin:17-jre
WORKDIR /app
COPY target/lab30-1.0.0.jar app.jar
EXPOSE 8282
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
