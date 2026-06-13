# Real-Time Weather Forecasting and Alert System

Spring Boot backend with REST APIs, Spring Data JPA, MySQL, scheduled refresh, alert rules, and a simple HTML/JS frontend.

## Requirements

- Java 17+
- Maven
- MySQL
- OpenWeatherMap API key

## Database

```sql
CREATE DATABASE weather_db;
```

## Environment

PowerShell:

```powershell
$env:WEATHER_API_KEY="your_openweathermap_key"
```

## Run Backend

```bash
mvn spring-boot:run
```

Backend runs at:

```text
http://localhost:8080
```

## Run Frontend

Open:

```text
frontend/index.html
```

## Main APIs

```text
GET    /api/weather/current?city=Delhi
GET    /api/weather/history?city=Delhi
GET    /api/forecast?city=Delhi
GET    /api/alerts?city=Delhi
POST   /api/locations
GET    /api/locations
DELETE /api/locations/{id}
```
