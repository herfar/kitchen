# ===== Этап 1: Сборка =====
FROM eclipse-temurin:21-jdk-jammy AS builder
WORKDIR /build

# Копируем Maven-обёртку и pom.xml для кеширования зависимостей
COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .
RUN chmod +x mvnw && ./mvnw dependency:go-offline -DskipTests

# Копируем исходный код и собираем jar
COPY src src
RUN ./mvnw package -DskipTests

# ===== Этап 2: Запуск =====
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app

# Создаём отдельного пользователя (безопасность)
RUN addgroup --system appgroup && adduser --system --ingroup appgroup appuser

# Копируем готовый jar из первого этапа
COPY --from=builder /build/target/*.jar app.jar

# Меняем владельца
RUN chown appuser:appgroup app.jar

USER appuser
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]