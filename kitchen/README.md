Kitchen IoT — Умная кухня на Spring Boot и Kafka

Учебный проект, демонстрирующий построение событийно-ориентированной архитектуры (Event-Driven Architecture) с использованием современных технологий Java-стека.

О проекте

Приложение эмулирует работу «умной кухни». Чайник (Kettle) может быть включен, нагрет до заданной температуры и выключен. Все изменения состояния транслируются в Apache Kafka в виде событий, которые обрабатываются другими компонентами системы (отправка email-уведомлений).

Технологический стек

Java 21
Spring Boot 4.2.x (Spring Web, Spring Data JPA, Spring Kafka, Spring Mail)
PostgreSQL 16 (хранение состояния)
Apache Kafka 3.7 (KRaft mode, без ZooKeeper)
Docker / Docker Compose (инфраструктура)
Lombok (для сокращения boilerplate-кода)
Jackson 3 (сериализация JSON)

Архитектура

Проект реализует паттерн Transactional Outbox (упрощенный) и событийно-ориентированное взаимодействие.

REST API принимает запрос на включение чайника.
KettleService сохраняет состояние в БД (статус HEATING, время закипания).
В Kafka отправляется событие KettleOnEvent.
Scheduler (каждые 5 секунд) опрашивает БД. Когда время закипания наступает, он меняет статус на BOILED и отправляет события KettleBoiledEvent и KettleOffEvent.
Consumer слушает топики Kafka и отправляет уведомления на email.

Топики Kafka

Топик	Событие	Описание
kettle-on-event	KettleOnEvent	Чайник включен, начало нагрева
kettle-events	KettleBoiledEvent	Чайник достиг целевой температуры
kettle-off-event	KettleOffEvent	Чайник завершил работу (вскипел или выключен вручную)

Запуск проекта

Предварительные требования

Установленный Docker и Docker Compose.
JDK 21.
Maven (или используйте встроенный mvnw).
1. Запуск инфраструктуры

В корне проекта выполните:

bash
docker compose up -d
Это поднимет PostgreSQL и Kafka.

2. Запуск приложения

Запустите KitchenApplication в вашей IDE или через консоль:

bash
./mvnw spring-boot:run
Приложение будет доступно по адресу: http://localhost:8080

API Endpoints

Создать чайник

POST /api/kettles

json
{
"name": "Bosch Smart Kettle",
"targetTemperature": 100.0
}
Включить конкретный чайник

PUT /api/kettles/turn-on

json
{
"name": "Bosch Smart Kettle"
}
Включить все чайники

PUT /api/kettles/turn-all-on

Выключить все чайники (принудительно)

PUT /api/kettles/turn-all-off
Останавливает нагрев всех чайников, находящихся в статусе HEATING, и переводит их в IDLE.

Получить список всех чайников

GET /api/kettles

Удалить чайник по имени

DELETE /api/kettles?name=Bosch Smart Kettle

Конфигурация

Основные настройки находятся в src/main/resources/application.yaml:

База данных: Подключение к PostgreSQL.
Kafka: Настройки продюсера и консьюмера (Jackson 3).
Mail: Настройки SMTP для отправки уведомлений (Яндекс.Почта).
Важно: Для работы email-уведомлений необходимо использовать «Пароль приложения» (App Password), а не обычный пароль от почты.

Мониторинг (в разработке)

В проект включены зависимости для Micrometer и OpenTelemetry. Экспорт метрик OTLP временно отключен в application.yaml (management.otlp.metrics.export.enabled: false). Для полноценного мониторинга планируется развертывание Grafana, Prometheus и Loki.

Тестирование

Проверка отправки событий и работы эндпоинтов осуществляется через Postman или встроенный HTTP Client в IntelliJ IDEA.

Проект создан в целях освежения памяти Kafka и Spring Boot 4.