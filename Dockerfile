FROM gradle:8.10.1-jdk21 AS build

WORKDIR /app

COPY build.gradle.kts .
COPY settings.gradle.kts .

COPY . .

RUN gradle clean

RUN gradle build --no-daemon -x test

FROM gradle:8.10.1-jdk21

WORKDIR /app

COPY --from=build /app/build/libs/*.jar app.jar
COPY --from=build /app/src/main/resources/*.properties .

EXPOSE 8080

USER gradle

# ENV APP_PORT=8081
# ENV APP_CONTEXT_PATH=/api
# ENV DB_URL=jdbc:postgresql://localhost:5432/kayla

ENTRYPOINT ["java", "-jar", "app.jar"]