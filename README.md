# TaskFlow

A complete, production-ready To-Do application with a **Spring Boot REST API** backend and **Android (Java)** client.

## Features

- **User Authentication** — Register, login, logout, forgot/reset password, JWT + refresh tokens
- **Task Management** — Create, edit, delete, complete tasks with priorities, due dates, categories
- **Categories & Tags** — Organize tasks with custom categories and tags
- **Offline Support** — Full offline functionality with Room database and automatic sync
- **Reminders** — Set date/time reminders with notifications (AlarmManager + WorkManager)
- **Recurring Tasks** — Daily, weekly, monthly, custom recurrence
- **Statistics** — Task completion rates, productivity tracking
- **Calendar View** — View tasks by date
- **Dark Mode** — Material Design 3 with light/dark themes
- **Search & Filter** — Search by title/description, filter by status/priority/category
- **Sort** — By due date, priority, newest, oldest, alphabetical

## Tech Stack

### Backend
| Technology | Version |
|------------|---------|
| Java | 21 LTS |
| Spring Boot | 3.3.5 |
| Spring Security | 6.x (JWT) |
| Spring Data JPA | Hibernate 6.x |
| PostgreSQL | 16 |
| springdoc-openapi | 2.6.0 (Swagger) |
| Maven | 3.9.x |
| Docker | Multi-stage build |

### Android
| Technology | Version |
|------------|---------|
| Java | 17 |
| compileSdk | 35 |
| minSdk | 26 (Android 8.0) |
| Room | 2.6.1 |
| Retrofit | 2.11.0 |
| Navigation | 2.8.5 |
| WorkManager | 2.10.0 |
| Firebase Auth | BOM 33.7.0 |
| Material Design | 1.12.0 |
| Glide | 4.16.0 |

## Architecture

```
┌─────────────────────────────────┐     ┌──────────────────────────┐
│       Android Client            │     │     Spring Boot API      │
│                                 │     │                          │
│  UI (Activities/Fragments/XML)  │     │  Controllers             │
│         ↓                       │     │      ↓                   │
│  ViewModels (LiveData)          │     │  Services                │
│         ↓                       │     │      ↓                   │
│  Repositories                   │────▶│  Repositories (JPA)      │
│    ↙        ↘                   │     │      ↓                   │
│ Room DB    Retrofit             │     │  PostgreSQL              │
│ (Offline)  (API Client)         │     │                          │
└─────────────────────────────────┘     └──────────────────────────┘
```

## API Endpoints

### Authentication
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/register` | Register new user |
| POST | `/api/auth/login` | Login |
| POST | `/api/auth/refresh` | Refresh access token |
| POST | `/api/auth/forgot-password` | Request password reset |
| POST | `/api/auth/reset-password` | Reset password |

### Users
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/users/me` | Get current user |
| PUT | `/api/users/me` | Update profile |
| DELETE | `/api/users/me` | Delete account |
| PUT | `/api/users/me/password` | Change password |

### Tasks
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/tasks` | List tasks (paginated, filtered) |
| GET | `/api/tasks/{id}` | Get task by ID |
| POST | `/api/tasks` | Create task |
| PUT | `/api/tasks/{id}` | Update task |
| DELETE | `/api/tasks/{id}` | Delete task (soft) |
| PATCH | `/api/tasks/{id}/complete` | Complete task |
| PATCH | `/api/tasks/{id}/status` | Update status |

### Categories
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/categories` | List categories |
| POST | `/api/categories` | Create category |
| PUT | `/api/categories/{id}` | Update category |
| DELETE | `/api/categories/{id}` | Delete category |

## Setup Instructions

### Prerequisites
- Java 21 JDK
- Maven 3.9+
- PostgreSQL 16+ (or use Docker)
- Android Studio (latest stable)
- Node.js (for Firebase CLI, optional)

### Backend Setup

1. **Clone the repository**
   ```bash
   git clone https://github.com/your-username/TaskFlow.git
   cd TaskFlow/backend
   ```

2. **Configure environment** — Copy and edit the environment file:
   ```bash
   cp ../.env.example .env
   # Edit .env with your database credentials and JWT secret
   ```

3. **Run with Docker** (recommended):
   ```bash
   docker-compose up --build
   ```
   This starts both the API and PostgreSQL.

4. **Run without Docker**:
   ```bash
   # Start PostgreSQL and create database 'taskflow'
   mvn spring-boot:run -Dspring-boot.run.profiles=dev
   ```
   Dev profile uses H2 in-memory database.

5. **Access Swagger UI**: http://localhost:8080/swagger-ui.html

### Android Setup

1. **Open in Android Studio**: Open `TaskFlow/android` as a project
2. **Add Firebase**: Place your `google-services.json` in `android/app/`
3. **Configure API URL**: Edit `app/build.gradle` → `buildTypes` → `debug` → `BASE_URL`
4. **Run**: Build and run on emulator or device

### Running Tests

```bash
# Backend tests
cd backend && mvn test

# Android unit tests
cd android && ./gradlew testDebugUnitTest
```

## Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `DATABASE_URL` | PostgreSQL JDBC URL | `jdbc:postgresql://localhost:5432/taskflow` |
| `DATABASE_USERNAME` | DB username | `taskflow_user` |
| `DATABASE_PASSWORD` | DB password | — |
| `JWT_SECRET` | JWT signing key (256+ bits) | — |
| `JWT_EXPIRATION` | Access token TTL (ms) | `900000` (15 min) |
| `JWT_REFRESH_EXPIRATION` | Refresh token TTL (ms) | `604800000` (7 days) |
| `SERVER_PORT` | Server port | `8080` |
| `CORS_ALLOWED_ORIGINS` | Allowed CORS origins | `*` |

## Project Structure

```
TaskFlow/
├── android/                        # Android application
│   └── app/src/main/java/com/taskflow/android/
│       ├── data/                   # Data layer (Room, Retrofit, Repositories)
│       ├── ui/                     # UI layer (Activities, Fragments, ViewModels)
│       ├── utils/                  # Utilities
│       ├── workers/                # WorkManager workers
│       └── notifications/          # Notification handling
├── backend/                        # Spring Boot API
│   └── src/main/java/com/taskflow/api/
│       ├── config/                 # Security, CORS, Swagger
│       ├── controller/             # REST controllers
│       ├── dto/                    # Request/Response DTOs
│       ├── entity/                 # JPA entities
│       ├── enums/                  # Enumerations
│       ├── exception/              # Exception handling
│       ├── repository/             # Spring Data repositories
│       ├── security/               # JWT, auth filters
│       ├── service/                # Business logic
│       └── specification/          # JPA specifications
├── database/                       # SQL schema
├── docs/                           # Documentation
└── .github/workflows/              # CI/CD
```

## Deployment

See [docs/deployment.md](docs/deployment.md) for complete deployment instructions.

## License

MIT License — see [LICENSE](LICENSE) for details.
