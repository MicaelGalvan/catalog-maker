# Etapa de build
FROM gradle:8.10.1-jdk21 AS build

WORKDIR /app

COPY build.gradle settings.gradle ./
COPY . .

# Evitar procesos innecesarios y usar sin daemon
RUN gradle clean build --no-daemon -x test

# Etapa de runtime optimizada para bajo consumo
FROM eclipse-temurin:21-jre-jammy AS runtime

# Crear usuario no-root
RUN addgroup --system appuser && adduser --system --ingroup appuser appuser

WORKDIR /app

# Solo copiar el jar necesario
COPY --from=build /app/build/libs/*.jar app.jar

# Evitar copiar propiedades si no son estrictamente necesarias
# COPY --from=build /app/src/main/resources/*.properties .

# Exponer puerto
EXPOSE 8080

USER appuser

ENV CLOUDINARY_CLOUD_NAME=dwz22guma \
    CLOUDINARY_API_KEY=974654816865185 \
    CLOUDINARY_API_SECRET=WVyhXrVzr_GmEkdIcD9WS5EcoqA \
    API_KEY=#r59ehkoN0iDtnBOS7osHBW7RdA@$Kd4^CA75TXL0Hu*^km3Rp

# Usar SerialGC y limitar el heap para entorno limitado
ENTRYPOINT ["java", \
  "-Xms128m", \
  "-Xmx512m", \
  "-XX:+UseSerialGC", \
  "-XX:MaxRAMPercentage=75", \
  "-XX:+ExitOnOutOfMemoryError", \
  "-jar", "app.jar"]