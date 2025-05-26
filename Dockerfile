FROM gradle:8.10.1-jdk21 AS build

WORKDIR /app

COPY build.gradle .
COPY settings.gradle .

COPY . .

RUN gradle clean

RUN gradle build --no-daemon -x test

FROM gradle:8.10.1-jdk21

WORKDIR /app

COPY --from=build /app/build/libs/*.jar app.jar
COPY --from=build /app/src/main/resources/*.properties .

EXPOSE 8080

USER gradle

ENV CLOUDINARY_CLOUD_NAME=dwz22guma
ENV CLOUDINARY_API_KEY=974654816865185
ENV CLOUDINARY_API_SECRET=WVyhXrVzr_GmEkdIcD9WS5EcoqA
ENV API_KEY=#r59ehkoN0iDtnBOS7osHBW7RdA@$Kd4^CA75TXL0Hu*^km3Rp

ENTRYPOINT ["java", "-jar", "app.jar"]