# URL Shortener

A URL shortener built with Spring Boot, MongoDB, Redis, and React. Supports custom aliases, expiry controls, click analytics, and rate limiting. Runs as a Docker Compose stack behind NGINX.

## Stack

| Layer      | Technology                    |
| ---------- | ----------------------------- |
| Backend    | Java 17, Spring Boot 3.2      |
| Database   | MongoDB 7                     |
| Cache      | Redis 7                       |
| Frontend   | React 18, Vite, TailwindCSS   |
| Deployment | Docker, Docker Compose, NGINX |

## Quick Start

```bash
git clone <repository-url>
cd url
docker-compose up -d
```

Frontend at `http://localhost:3000`, API at `http://localhost:8080`.

## Development

### Backend

```bash
cd backend
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

Needs Java 17+, Maven 3.8+, MongoDB on `localhost:27017`, Redis on `localhost:6379`.

### Frontend

```bash
cd frontend
npm install
npm run dev
```

Needs Node.js 18+.

## API

### Create short URL

```http
POST /api/url
Content-Type: application/json

{
  "longUrl": "https://example.com/very/long/url",
  "customAlias": "my-link",
  "expiryMinutes": 60
}
```

`customAlias` and `expiryMinutes` are optional. Default expiry is 1440 minutes (24h).

```json
{
  "shortCode": "my-link",
  "shortUrl": "http://localhost:8080/my-link",
  "longUrl": "https://example.com/very/long/url",
  "createdAt": "2024-01-15T10:30:00Z",
  "expiry": "2024-01-15T11:30:00Z",
  "isCustomAlias": true
}
```

### Redirect

```http
GET /{shortCode}
```

Returns `302 Found` to the original URL.

### Analytics

```http
GET /api/url/{shortCode}/analytics
```

```json
{
  "shortCode": "my-link",
  "longUrl": "https://example.com/very/long/url",
  "createdAt": "2024-01-15T10:30:00Z",
  "expiry": "2024-01-15T11:30:00Z",
  "clickCount": 42,
  "lastAccessed": "2024-01-15T10:45:00Z",
  "activeDurationSeconds": 900,
  "isCustomAlias": true,
  "isActive": true
}
```

### Delete

```http
DELETE /api/url/{shortCode}
```

Returns `204 No Content`.

### Update expiry

```http
PATCH /api/url/{shortCode}/expiry
Content-Type: application/json

{
  "expiryMinutes": 120
}
```

### Health check

```http
GET /api/health
```

Returns `200 OK` with body `OK`.

## Configuration

| Variable                 | Description               | Default                                  |
| ------------------------ | ------------------------- | ---------------------------------------- |
| `MONGODB_URI`            | MongoDB connection string | `mongodb://localhost:27017/urlshortener` |
| `REDIS_HOST`             | Redis host                | `localhost`                              |
| `REDIS_PORT`             | Redis port                | `6379`                                   |
| `APP_BASE_URL`           | Base URL for short links  | `http://localhost:8080`                  |
| `CORS_ALLOWED_ORIGINS`   | Allowed CORS origins      | `http://localhost:3000`                  |
| `RATELIMIT_ENABLED`      | Enable rate limiting      | `true`                                   |
| `RATELIMIT_CREATE_MAX`   | Max create requests/min   | `10`                                     |
| `RATELIMIT_REDIRECT_MAX` | Max redirect requests/min | `100`                                    |
| `DEFAULT_EXPIRY_MINUTES` | Default link expiry       | `1440`                                   |

## Deployment

### Docker Compose

```bash
cp .env.example .env
nano .env
docker-compose up -d
docker-compose logs -f
```

### AWS EC2

1. Launch a t2.medium or larger
2. Install Docker and Docker Compose
3. Clone the repo and edit `.env`
4. `docker-compose up -d`
5. Open ports 80 and 443 in the security group

### Render

1. New Web Service, connect repo
2. Build: `cd backend && ./mvnw clean package -DskipTests`
3. Start: `java -jar backend/target/*.jar`
4. Add environment variables
5. Deploy frontend as a Static Site separately

### Railway

1. New project from GitHub
2. Railway picks up Docker and Spring Boot automatically
3. Add MongoDB and Redis plugins
4. Set environment variables, deploy

## Architecture

```
Client --> NGINX --> Spring Boot --> MongoDB
                                --> Redis
                                --> React (static)
```

On redirect: Redis is checked first. On a miss, MongoDB is queried and the result is cached before returning the 302.

## Rate Limiting

| Endpoint        | Limit               |
| --------------- | ------------------- |
| POST /api/url   | 10 requests/minute  |
| GET /{shortCode}| 100 requests/minute |

Per IP, resets every minute.

## Tests

```bash
# Backend
cd backend
./mvnw test      # unit
./mvnw verify    # integration

# Frontend
cd frontend
npm test
```

## Project Structure

```
url/
├── backend/
│   └── src/main/java/com/urlshortener/
│       ├── controller/
│       ├── service/
│       ├── repository/
│       ├── entity/
│       ├── dto/
│       ├── exception/
│       ├── config/
│       └── util/
├── frontend/
│   └── src/
│       ├── components/
│       ├── pages/
│       └── services/
├── nginx/
├── mongo-init/
├── docker-compose.yml
└── README.md
```

## License

See [LICENSE](LICENSE).
