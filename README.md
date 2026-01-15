# Система бронирования отелей — микросервисная архитектура на Spring Boot
Разработано с использованием: Java 17, Spring Boot 3.5.x, Spring Cloud, JWT, H2, Eureka, Gateway, Feign, Lombok, JUnit

## Описание проекта
Проект представляет собой распределённую систему бронирования отелей, реализованную на основе микросервисной архитектуры. 
Система состоит из четырёх независимых Spring Boot-сервисов, взаимодействующих через REST API и Service Discovery (Eureka). 
Основная цель — обеспечить надёжное, безопасное и согласованное бронирование номеров с двухшаговой транзакцией, идемпотентностью, компенсацией сбоев и ролевым доступом.

Система полностью соответствует требованиям современных распределённых приложений:
- Безопасность через JWT
- Согласованность данных 
- Идемпотентность через correlationId
- Сквозная логика с корреляцией запросов
- Тестирование и документация

Архитектура системы

| Название сервиса | Порт | Роль                        | Технологии                  |
|------------------|------|-----------------------------|-----------------------------|
| Eureka Server    | 8761 | Регистр сервисов            | Spring Cloud Netflix Eureka |
| API Gateway      | 8080 | Маршрутизация               | Spring Cloud Gateway, ForwardAuthorizationHeaderFilter      |
| Booking Service  | 8082 | Управление бронированиями, регистрация/авторизация пользователей | Spring Boot, JPA, H2, Feign, JWT, Lombok     |
| Hotel Service    | 8081 | Управление отелями и номерами, проверка доступности         | Spring Boot, JPA, H2, JWT, Lombok            |

- Все сервисы используют in-memory H2 для упрощения развёртывания
- JWT-токен генерируется в Booking Service и передаётся сквозь Gateway в backend-сервисы
- Каждый сервис самостоятельно проверяет JWT — это Resource Server-архитектура
- Нет глобальных транзакций — только локальные + компенсация

## Структура проекта
<pre><code>BookingApp/
├── eureka-server/             # Регистр сервисов
├── api-gateway/               # Маршрутизация и проксирование
├── booking-service/           # Бронирования, пользователи, авторизация
└── hotel-service/             # Управление отелями, номерами, доступностью

Каждый сервис — отдельный Maven-проект с собственной структурой:
src/main/java/com/hotel/booking/
├── config/          # Spring-конфигурации
├── controller/      # REST-эндпоинты
├── dto/             # DTO (Data Transfer Objects)
├── entity/          # JPA-сущности
├── repository/      # Spring Data JPA
├── service/         # Бизнес-логика
├── security/        # JWT, UserDetailsService, Filter
├── client/          # Feign-клиенты (для вызовов других сервисов)
└── filter/          # Кастомные фильтры (например, ForwardAuthorizationHeaderFilter)
</code></pre>

## Безопасность и аутентификация
- JWT (JSON Web Token)

Роли:
- USER — может регистрироваться, бронировать, просматривать свои брони
- ADMIN — может управлять отелями, номерами, пользователями
 
Каждый сервис:
- Booking, Hotel — Resource Server, проверяющий JWT самостоятельно
- API Gateway пропускает токен в backend

Внутренние вызовы (confirm-availability, release) защищены:
- Требуется заголовок X-Internal-Request: true
- Требуется роль INTERNAL в JWT (генерируется вручную для Feign-клиентов)

Дополнительный фильтр в Hotel Service блокирует доступ без заголовка.

## Алгоритм бронирования (двухшаговая согласованность)
#### При создании бронирования:
1) Booking Service создаёт запись в БД в статусе PENDING с уникальным correlationId.
2) Booking Service вызывает POST /api/rooms/{id}/confirm-availability в Hotel Service с correlationId.
3) Hotel Service:
- Проверяет, не было ли уже подтверждения с этим correlationId → идемпотентность
- Проверяет, не пересекаются ли даты с существующими блокировками (BookingLock)
4) Если всё ок — создаёт BookingLock и возвращает true
5) Если ответ успешен → Booking Service переводит бронирование в CONFIRMED
6) Если ошибка / тайм-аут → Booking Service:
- Переводит бронирование в CANCELLED
- Вызывает POST /api/rooms/{id}/release для снятия блокировки
- Логирует компенсацию с correlationId

##### Идемпотентность: повторный вызов /confirm-availability с тем же correlationId → возвращает true без дублирования.
##### Компенсация: гарантировано снимает блокировку даже при сбое.
##### Сквозная корреляция: correlationId логируется во всех сервисах.

## Роли
- USER:	регистрация, авторизация, просмотр отелей, создание броней, просмотр своих броней
- ADMIN:	все операции USER + CRUD отелей, номеров, пользователей, просмотр статистики

Проверка доступа:
- Каждый сервис (Booking, Hotel, Gateway) — Resource Server.
- Проверка JWT происходит внутри каждого сервиса (не только в Gateway).
- Роли проверяются через @PreAuthorize("hasRole('ADMIN')").

## Эндпоинты
API Gateway (маршрутизация)
Маршрут	Назначение
- GET /api/bookings/** → booking-service	Все операции бронирования
- GET /api/user/** → booking-service	Регистрация, авторизация, управление пользователями
- GET /api/hotels/** → hotel-service	Управление отелями
- GET /api/rooms/** → hotel-service	Управление номерами
  
#### Booking Service
- POST /api/user/register -	Регистрация, возвращает JWT
- POST /api/user/auth -	Авторизация, возвращает JWT
- POST /api/bookings -	Создание бронирования (autoSelect)
- GET /api/bookings - Список бронирований пользователя
- GET /api/bookings/{id} - Получение бронирования 
- DELETE /api/bookings/{id}	- Отмена бронирования
- GET /api/bookings/all	- Все бронирования
- GET /api/bookings/status/{status}	- По статусу
- DELETE /api/user/{id}	- Удаление пользователя
- POST /api/user - Создание пользователя
- PATCH /api/user/{id}	- Обновление пользователя
 
#### Hotel Service
- POST /api/hotels	- Создать отель
- GET /api/hotels - Список отелей
- GET /api/hotels/{id} - Получить отель
- POST /api/rooms - Создать номер
- GET /api/rooms - Список всех доступных номеров
- GET /api/rooms/recommend - Список рекомендованных номеров
- POST /api/rooms/{id}/confirm-availability	- Подтвердить доступность (только из Booking Service)
- POST /api/rooms/{id}/release - Снять блокировку (только из Booking Service)
- GET /api/rooms/statistics	- Статистика загруженности
- PUT /api/rooms/{id} -	Обновить номер
- DELETE /api/rooms/{id} - Удалить номер

### Тестирование
- JUnit 5 + MockMvc/WebTestClient
- Интеграционные тесты

#### Проверить регистрацию сервисов
curl http://localhost:8761/eureka/apps

#### Получить JWT-токен
curl -X POST http://localhost:8080/api/user/auth \
-H "Content-Type: application/json" \
-d '{"username":"user1","password":"password123"}'

#### Тестовое бронирование
curl -X POST http://localhost:8080/api/bookings \
-H "Authorization: Bearer {token}" \
-H "Content-Type: application/json" \
-d '{"roomId":101,"startDate":"2024-03-01","endDate":"2024-03-05"}'