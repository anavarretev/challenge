# =========================
# 1. Build stage
# =========================
FROM maven:3.9.9-eclipse-temurin-21 AS builder

WORKDIR /app

# Copiamos el pom para cachear dependencias
COPY pom.xml .
RUN mvn -B -q -e -DskipTests dependency:go-offline

# Copiamos el código
COPY src ./src

# Construimos el jar
RUN mvn clean package -DskipTests

# =========================
# 2. Runtime stage (mas liviano)
# =========================
FROM eclipse-temurin:21-jre-jammy

WORKDIR /app

# Crear usuario no root (buena practica de seguridad)
RUN useradd -m springuser

# Copiar solo el jar generado
COPY --from=builder /app/target/*.jar app.jar

# Cambiar permisos a usuario y grupo a springuser dejandolo como dueño del directorio /app y su contenido
RUN chown -R springuser:springuser /app

USER springuser

# Variables de entorno para consumo controlado de momoira ram, hasta el 75% del total de ram
ENV JAVA_TOOL_OPTIONS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0"

# Exponer puerto (ajusta si usas otro)
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]