# procurement-system

## Запуск
```bash
docker-compose up --build
```

- Frontend: http://localhost:4200
- request-service API: http://localhost:8080/api
- Swagger: http://localhost:8080/swagger-ui.html
- NATS monitor: http://localhost:8222
- matching-service health: http://localhost:8081/actuator/health

## Сервисы
- request-service (8080): управление заявками, REST API
- matching-service (8081): подбор предложений, слушает NATS
- frontend (4200): UI для создания заявок и просмотра результатов подбора

## API (кратко)
- POST /api/requests — создать заявку
- GET /api/requests/{id} — получить заявку
- POST /api/requests/{id}/match — запустить подбор
- GET /api/requests/{id}/offers — получить предложения

## Упрощения
- Внешний REST API эмулируется захардкоженными данными
- Аутентификация не реализована
- Оба сервиса используют одну БД (разные схемы не разделены)
