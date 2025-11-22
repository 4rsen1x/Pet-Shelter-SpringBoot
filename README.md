# Система управления приютом для животных

REST API для управления приютом домашних животных с полным функционалом CRUD операций для пород, питомцев, усыновителей и заявок на усыновление.

## Быстрый старт


### 1. Тестирование приложения перед запуском
```bash
make test
```

### 2. Запуск приложения
```bash
make up
```

### 3. Загрузка тестовых данных
```bash
make load-data
```

### 4. Остановка приложения
```bash
make down
```

## API

### Породы (Breeds)
```bash
# Список всех пород
GET /api/breeds

# Создание породы
POST /api/breeds
Content-Type: application/json
{"name": "Лабрадор", "species": "DOG", "averageLifespan": 12}

# Получение породы по ID
GET /api/breeds/{id}

# Обновление породы
PUT /api/breeds/{id}

# Удаление породы
DELETE /api/breeds/{id}
```

### Питомцы (Pets)
```bash
# Список всех питомцев
GET /api/pets

# Создание питомца
POST /api/pets
Content-Type: application/json
{"name": "Барсик", "breedId": 1, "age": 3, "gender": "MALE", "arrivalDate": "2024-01-15"}

# Поиск по породе
GET /api/pets/breed/{breedId}
```

### Усыновители (Adopters)
```bash
# Список усыновителей
GET /api/adopters

# Создание усыновителя
POST /api/adopters
Content-Type: application/json
{"firstName": "Иван", "lastName": "Иванов", "email": "ivan@example.com", "phone": "+79991234567"}
```

### Заявки на усыновление (Adoption Applications)
```bash
# Список заявок
GET /api/adoption-applications

# Создание заявки
POST /api/adoption-applications
Content-Type: application/json
{"petId": 1, "adopterId": 1, "applicationDate": "2024-01-20"}

# Одобрение заявки
POST /api/adoption-applications/{id}/approve

# Отклонение заявки
POST /api/adoption-applications/{id}/reject
```

## Технологии

- **Backend**: Java 17, Spring Boot 3.2.0
- **База данных**: PostgreSQL 15
- **ORM**: Spring Data JPA
- **Тестирование**: JUnit 5, Mockito, H2 (для интеграционных тестов)
- **Сборка**: Maven
- **Контейнеризация**: Docker, Docker Compose
- **Валидация**: Spring Validation (Jakarta Validation)

## Лицензия

MIT License
