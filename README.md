# ⚡ Task Manager API

A **scalable REST API** built with **Spring Boot 3**, **MySQL**, and **JWT Authentication**, featuring Role-Based Access Control (RBAC) and a single-page React frontend.

---

## 🏗️ Tech Stack

| Layer       | Technology                        |
|-------------|-----------------------------------|
| Backend     | Java 17, Spring Boot 3.2          |
| Security    | Spring Security + JWT (JJWT)      |
| Database    | MySQL 8.x + Spring Data JPA       |
| Validation  | Jakarta Validation (Bean Validation) |
| Docs        | SpringDoc OpenAPI 3 (Swagger UI)  |
| Frontend    | React 18 (single HTML file)       |

---

## 🚀 Getting Started

### Prerequisites
- Java 17+
- Maven 3.8+
- MySQL 8.x running locally

### 1. Clone & Configure

```bash
git clone https://github.com/yourusername/task-manager-api.git
cd task-manager-api
```

Edit `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/taskmanager_db?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=YOUR_PASSWORD
```

### 2. Run the Backend

```bash
mvn spring-boot:run
```

The API will start at `http://localhost:8080`

### 3. Open the Frontend

Open `frontend/index.html` directly in your browser (no build step needed).

---

## 📚 API Documentation

Swagger UI: **http://localhost:8080/swagger-ui.html**
OpenAPI JSON: **http://localhost:8080/api-docs**

---

## 🔐 Authentication Flow

```
POST /api/v1/auth/register  →  Returns JWT token
POST /api/v1/auth/login     →  Returns JWT token

All other requests: Header:  Authorization: Bearer <token>
```

---

## 📋 API Endpoints — v1

### Auth
| Method | Endpoint                   | Auth     | Description         |
|--------|----------------------------|----------|---------------------|
| POST   | `/api/v1/auth/register`    | Public   | Register new user   |
| POST   | `/api/v1/auth/login`       | Public   | Login, get JWT      |

### Tasks (USER role)
| Method | Endpoint                   | Auth     | Description                        |
|--------|----------------------------|----------|------------------------------------|
| POST   | `/api/v1/tasks`            | Required | Create a task                      |
| GET    | `/api/v1/tasks`            | Required | List own tasks (filter + paginate) |
| GET    | `/api/v1/tasks/{id}`       | Required | Get task by ID                     |
| PUT    | `/api/v1/tasks/{id}`       | Required | Update task                        |
| DELETE | `/api/v1/tasks/{id}`       | Required | Delete task                        |

### Admin (ADMIN role only)
| Method | Endpoint                   | Auth     | Description             |
|--------|----------------------------|----------|-------------------------|
| GET    | `/api/v1/admin/tasks`      | ADMIN    | Get all users' tasks    |
| DELETE | `/api/v1/admin/tasks/{id}` | ADMIN    | Delete any task         |

---

## 🗄️ Database Schema

```sql
-- Users
CREATE TABLE users (
  id         BIGINT AUTO_INCREMENT PRIMARY KEY,
  name       VARCHAR(100) NOT NULL,
  email      VARCHAR(150) NOT NULL UNIQUE,
  password   VARCHAR(255) NOT NULL,       -- BCrypt hashed
  role       ENUM('USER','ADMIN') NOT NULL DEFAULT 'USER',
  active     BOOLEAN NOT NULL DEFAULT TRUE,
  created_at DATETIME,
  updated_at DATETIME
);

-- Tasks
CREATE TABLE tasks (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY,
  title       VARCHAR(200) NOT NULL,
  description TEXT,
  status      ENUM('TODO','IN_PROGRESS','DONE') DEFAULT 'TODO',
  priority    ENUM('LOW','MEDIUM','HIGH') DEFAULT 'MEDIUM',
  due_date    DATE,
  user_id     BIGINT NOT NULL,
  created_at  DATETIME,
  updated_at  DATETIME,
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);
```

> Tables are auto-created by Hibernate on first run (`spring.jpa.hibernate.ddl-auto=update`).

---

## 🔒 Security Practices

- **BCrypt** password hashing (strength 10)
- **JWT** signed with HS256, configurable expiry (default 24h)
- **Stateless** sessions (no server-side session)
- **Input validation** via Jakarta Bean Validation on all DTOs
- **Method-level security** with `@PreAuthorize` for admin routes
- **CORS** configured for cross-origin frontend access

---

## 📁 Project Structure

```
src/main/java/com/taskmanager/
├── config/          # SecurityConfig, SwaggerConfig
├── controller/      # AuthController, TaskController, AdminController
├── dto/
│   ├── request/     # RegisterRequest, LoginRequest, TaskRequest
│   └── response/    # ApiResponse, AuthResponse, TaskResponse, PagedResponse
├── entity/          # User, Task
├── exception/       # GlobalExceptionHandler, custom exceptions
├── repository/      # UserRepository, TaskRepository
├── security/        # JwtUtils, JwtAuthenticationFilter, UserDetailsServiceImpl
└── service/         # AuthService, TaskService
```

---

## 📈 Scalability Note

See [SCALABILITY.md](SCALABILITY.md) for architecture decisions.
