# Smart Coworking Space Management System

![Java](https://img.shields.io/badge/Java-21-orange.svg)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.5-brightgreen.svg)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue.svg)
![MongoDB](https://img.shields.io/badge/MongoDB-8-leaf.svg)
![Docker](https://img.shields.io/badge/Docker-Enabled-blue.svg)

**Smart Coworking** - це сучасна веб-платформа для управління простором коворкінгу. Проект дозволяє користувачам переглядати каталог кімнат, застосовувати фільтри, здійснювати бронювання та отримувати підтвердження на email. Адміністратори мають зручну панель для керування просторами та відстеження статистики.

---

## Архітектура проекту

Проект побудовано за монолітною архітектурою з використанням патерну MVC та змішаним підходом до збереження даних (SQL + NoSQL).

![Monolithic Architecture](images/monolithic_architecture.png)

---

## Ключовий функціонал

***Для користувачів:***   

- інтерактивний каталог: перегляд доступних кімнат (Open Space, Meeting Rooms, Private Offices);
- пошук і фільтрація: фільтрація за типом кімнати та максимальною ціною;
- пагінація: зручний поділ списку кімнат на сторінки;
- бронювання: вибір часу та дати з автоматичною валідацією;
- email-сповіщення: Асинхронна відправка листів при успішному бронюванні (через Mailtrap);
- відгуки: можливість залишати оцінки та коментарі (зберігаються в MongoDB).

***Для адміністраторів:***   

- Admin Dashboard: централізована панель керування;
- CRUD операції: створення, редагування та видалення робочих просторів;
- завантаження файлів: завантаження фотографій для кожної кімнати;
- управління: перегляд усіх бронювань та логів активності.

---

## Технологічний стек

- Backend: Java 21, Spring Boot 3 (Web, Data JPA, Data MongoDB, Security, Validation, Mail)
- Frontend: Thymeleaf, HTML5, Tailwind CSS
- Databases: PostgreSQL (основна бізнес-логіка), MongoDB (описи, відгуки, динамічні дані), H2 (для тестів)
- Tools: Docker & Docker Compose, Maven, Flyway (для міграцій БД)
- API Docs: Swagger (OpenAPI 3)

---

## Запуск проекту

Найпростіший спосіб запустити проект - використати Docker. Не потрібно локально встановлювати бази даних, Docker зробить все автоматично.

***Передумови:***

- встановлений Docker та Docker Compose;
- встановлений Git.

***Кроки:***

1. Зклонувати репозиторій:   
```
git clone https://github.com/alisha2112/smart-coworking.git
cd smart-coworking
```

2. Запустити збірку та контейнери однією командою:
```
docker compose up --build
```

3. Відкрити додаток у браузері:
- Головна сторінка: http://localhost:8080/
- Документація API (Swagger): http://localhost:8080/swagger-ui.html

---

## Скріншоти

***Головна сторінка***
![](images/home_page.png)
***Сторінка каталогу***
![](images/catalog.png)
***Сторінка реєстрації нового користувача***
![](images/registration.png)
***Сторінка логіну***
![](images/login.png)
***Сторінка оформлення нового бронювання***
![](images/booking.png)
***Сторінка перегляду історії бронювань***
![](images/list_of_bookings.png)
***Сторінка дашборду для адміністратора***
![](images/dashboard.png)
![](images/new_workspace.png)

---

## Тестування

У проекті реалізовано інтеграційне тестування із підняттям повного Spring Context.
Для того, щоб не впливати на основну базу PostgreSQL, тести налаштовані на роботу з in-memory базою даних H2.
Також використано ізоляцію зовнішніх сервісів за допомогою `@MockitoBean` (наприклад, для `EmailService`).

Запуск тестів:
```
mvn clean test
```

---

## Автор
**Alina Tomchak**
