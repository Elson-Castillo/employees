FROM eclipse-temurin:21-jre

WORKDIR /app
COPY target/empleados-0.0.1-SNAPSHOT.jar app.jar

RUN chown -R 10001:10001 /app
USER 10001:10001

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
