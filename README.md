# Spring Hotel Booking — микросервисная система бронирования

Учебный проект: микросервисная архитектура на Spring Boot с **API Gateway**, **Eureka Service Discovery**,
а также сервисами **Hotel** (отели/номера) и **Booking** (бронирования + авторизация).

## Описание проекта

Проект — REST API для системы бронирования отелей на Spring Boot в микросервисной архитектуре.
Цель — собрать распределённое приложение из нескольких сервисов, которые реализуют бронирование,
управление отелями/номерами и маршрутизацию запросов через API Gateway.

Ключевые акценты проекта:
- безопасная аутентификация и авторизация (**JWT**, роли **USER/ADMIN**);
- алгоритм планирования занятости номеров на основе статистики бронирований (**timesBooked**, без “тяжёлой” аналитики);
- согласованность данных между сервисами: **двухшаговое подтверждение** бронирования с **компенсацией** при сбое.

## Архитектура

Клиент ходит **только в Gateway**. Gateway маршрутизирует запросы в сервисы, а сервисы регистрируются в Eureka.  
Booking Service для саги вызывает internal API Hotel Service **напрямую** (не через Gateway).


```
Client (Bearer JWT)
        |
        v
Gateway :8080 (routes + JWT, hides internal paths)
   |                         |
   v                         v
Booking :8081  <--- INTERNAL --->  Hotel :8082
 (auth+bookings, saga)        (hotels/rooms, holds+stats)
        \________Eureka :8762 (discovery) _______/
```

Важно:
- Internal ручки Hotel (`confirm-availability`, `commit`, `release`) **не публикуются через Gateway**.
- Каждый сервис сам валидирует JWT (Resource Server), т.е. безопасность не “только на Gateway”.

## Состав и порты
- **eureka-server** (**8762**) — Service Discovery
- **api-gateway** (**8080**) — маршрутизация + проверка JWT + скрытие internal путей
- **hotel-service** (**8082**) — CRUD отелей/номеров + статистика `timesBooked` + internal hold/commit/release
- **booking-service** (**8081**) — регистрация/авторизация + CRUD бронирований + сага

## Быстрый запуск (Windows 11 / VS Code)
Требования: JDK 17+, Maven.

Запуск (в отдельных терминалах, из корня проекта):

```bash
mvn -pl eureka-server spring-boot:run
mvn -pl api-gateway spring-boot:run
mvn -pl hotel-service spring-boot:run
mvn -pl booking-service spring-boot:run
```

Проверка Eureka:
- `http://localhost:8762` → все сервисы должны быть **UP**.

## Swagger / OpenAPI
- booking-service: `http://localhost:8081/swagger-ui/index.html`
- hotel-service: `http://localhost:8082/swagger-ui/index.html`  
OpenAPI JSON: `/v3/api-docs`

> Через Gateway ходим на `/api/**`, Swagger удобнее смотреть напрямую на сервисах.

### Авторизация в Swagger UI
Swagger UI **открывается без токена** (эндпойнты `/swagger-ui/**` и `/v3/api-docs/**` разрешены `permitAll()`),
чтобы страница не падала с `401` при загрузке HTML/JS.

При этом **все бизнес-эндпойнты остаются защищёнными JWT**. Поэтому для вызова защищённых ручек из Swagger:

1) Получи токен через Gateway:
   - `POST http://localhost:8080/api/user/auth`
   - body: `{"username":"user","password":"user123"}` или `{"username":"admin","password":"admin123"}`

2) В Swagger UI нажми **Authorize** (замочек) и вставь:
   - `Bearer <TOKEN>`

После этого Swagger будет отправлять заголовок `Authorization: Bearer ...` автоматически.


## JWT и роли
JWT хранит роли в claim **roles** как массив строк: `["USER"]`, `["ADMIN"]`, `["INTERNAL"]`.

- **USER** — просмотр отелей/номеров, операции со своими бронированиями
- **ADMIN** — CRUD отелей/номеров/пользователей, статистика
- **INTERNAL** — только технические эндпойнты Hotel Service для саги

### Данные по умолчанию
Данные поднимаются через `data.sql` (H2 in-memory):
- `user / user123` (роль USER)
- `admin / admin123` (роль ADMIN)
- несколько отелей и номеров, плюс история `timesBooked`

## Ключевые эндпойнты

### Gateway (маршрутизация)
- `/api/bookings/**` → booking-service
- `/api/hotels/**` и `/api/rooms/**` → hotel-service
- internal endpoints Hotel Service через Gateway **заблокированы** (скрыты от клиента)

### Booking Service
- `POST /api/user/register` — регистрация (возвращает JWT)
- `POST /api/user/auth` — логин (возвращает JWT)

Админ-операции:
- `POST /api/user` — создать пользователя (ADMIN)
- `PATCH /api/user` — обновить пользователя (ADMIN)
- `DELETE /api/user?id={id}` — удалить пользователя (ADMIN)

Бронирования:
- `POST /api/bookings` — создать бронирование (USER/ADMIN)
  - `requestId` обязателен (идемпотентность)
  - если `userId` не указан, берётся из JWT `sub`
  - `autoSelect=true` → roomId игнорируется, номер выбирается через `/api/rooms/recommend?startDate&endDate`
- `GET /api/bookings?page=&size=` — история бронирований пользователя (или `userId` для ADMIN)
- `GET /api/bookings/{id}` — получить бронирование (только своё, либо ADMIN)
- `DELETE /api/bookings/{id}` — отменить бронирование (только своё, либо ADMIN)

### Hotel Service
Публичные:
- `GET /api/hotels` — список отелей (USER/ADMIN)
- `POST /api/hotels` — создать отель (ADMIN)
- `POST /api/rooms` — создать номер (ADMIN)
- `GET /api/rooms?startDate=YYYY-MM-DD&endDate=YYYY-MM-DD` — свободные номера на период (USER/ADMIN)
- `GET /api/rooms/recommend?startDate=YYYY-MM-DD&endDate=YYYY-MM-DD` — рекомендованные номера (USER/ADMIN)
  - сортировка: `timesBooked ASC`, затем `id ASC`

Админ-статистика:
- `GET /api/rooms/stats?startDate=...&endDate=...` — статистика (ADMIN)

Internal (только INTERNAL, напрямую в hotel-service, не через gateway):
- `POST /api/rooms/{id}/confirm-availability` — поставить hold на период (идемпотентно по requestId)
- `POST /api/rooms/{id}/commit` — финализировать hold, увеличить `timesBooked` (идемпотентно)
- `POST /api/rooms/{id}/release` — компенсация: снять hold

## Схема БД (H2, in-memory)

### booking-service
- `users`: `id`, `username` (unique), `password`, `role`
- `bookings`: `id`, `user_id`, `room_id`, `start_date`, `end_date`, `status`, `request_id` (unique), `created_at`

### hotel-service
- `hotels`: `id`, `name`, `address`
- `rooms`: `id`, `hotel_id`, `number`, `available`, `times_booked`
- `room_holds`: `id`, `room_id`, `request_id` (unique), `start_date`, `end_date`, `status` (HELD/COMMITTED/RELEASED)

> `available` — операционная доступность (ремонт/вывод из эксплуатации). Занятость по датам определяется через `room_holds`.

## Сага (2 шага + компенсация)
1) booking-service создаёт бронирование **PENDING** (локальная транзакция)
2) вызывает `confirm-availability` в hotel-service (Retry/Timeout/CircuitBreaker)
3) при успехе → **CONFIRMED** и `commit` (best-effort для статистики)
4) при ошибке/тайм-ауте → **CANCELLED** и `release` (если hold успели поставить)

## Архитектурные решения (ADR)

###  JWT + роли валидируются в каждом сервисе
**Решение:** все сервисы (gateway/booking/hotel) настроены как Resource Server и валидируют HS256 JWT по общему `app.jwt.secret`.  
**Почему:** безопасность сохраняется даже при прямом вызове сервиса (не только через gateway). Роли `USER/ADMIN/INTERNAL` задают доступ.

### Сага подтверждения + идемпотентность по requestId
**Решение:** orchestration saga в booking-service: `PENDING → CONFIRMED` при успехе, иначе `CANCELLED` + компенсация `release`.  
**Почему:** нельзя делать “общую транзакцию” между микросервисами; `requestId` защищает от дублей при ретраях/повторах.

### Конкурентность и блокировки на стороне hotel-service
**Решение:** hotel-service — источник истины по занятости; проверка пересечений по `[startDate, endDate)` и транзакции + pessimistic lock (where needed).  
**Почему:** несколько параллельных бронирований одного номера должны приводить к максимум одному CONFIRMED, остальные — 409, без гонок/500.

### Internal API Hotel скрыто от внешнего клиента через Gateway
**Решение:** пути `confirm-availability/commit/release` не доступны через gateway (скрыты/deny).  
**Почему:** иначе любой пользователь мог бы держать/освобождать номер или портить статистику. Internal доступ — только сервис-к-сервису с ролью `INTERNAL`.

## Трассировка
- Gateway генерирует/прокидывает `X-Request-Id`.
- booking-service и hotel-service кладут `X-Request-Id` в MDC как `traceId` → видно в логах на ключевых шагах.

## Тесты
### Что покрывают тесты

**booking-service**
- `BookingControllerTest` — базовые проверки API бронирований: создание/получение/список, валидация и статусы (в т.ч. 401/403/409).
- `BookingFlowTest` — end-to-end сценарий саги: `PENDING → CONFIRMED`, а при конфликте/ошибке Hotel — `CANCELLED` + компенсация (release).
- `UserAdminControllerTest` — CRUD пользователей доступен только **ADMIN** (USER получает 403).

**hotel-service**
- `RoomRecommendTest` — рекомендация номеров: сортировка **timesBooked ASC**, при равенстве **id ASC**, плюс фильтрация по датам.
- `RoomRecommendAndInternalSecurityTest` — security для internal ручек:
  `confirm-availability/commit/release` требуют роль **INTERNAL** (и не должны быть доступны как USER/ADMIN через внешние сценарии).

> Все тесты поднимают контекст Spring и используют H2 in-memory, поэтому сервисы отдельно запускать не нужно — достаточно `mvn test`.

Запуск всех тестов:
```bash
mvn test
```

Только по сервисам:
```bash
mvn -pl booking-service test
mvn -pl hotel-service test
```
