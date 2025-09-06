# SynergySphere MVP

A production-ready team collaboration platform built with Java Spring Boot and React TypeScript, following Clean Architecture principles and Domain-Driven Design.

## 🚀 Features

- **User Management**: JWT-based authentication with role-based access control
- **Team Collaboration**: Create and manage teams with different roles
- **Project Management**: Organize work into projects with deadlines and progress tracking
- **Task Management**: Kanban-style task management with priorities and assignments
- **Real-time Chat**: WebSocket-based messaging system for team communication
- **File Management**: Secure file upload and sharing capabilities
- **Responsive UI**: Modern React frontend with TailwindCSS

## 🏗️ Architecture

### Backend (Java Spring Boot)
- **Clean Architecture** with 4 layers:
  - Domain Layer: Core business logic and entities
  - Application Layer: Use cases and service orchestration
  - Infrastructure Layer: Database, messaging, external services
  - Interface Layer: REST APIs and WebSocket endpoints

### Frontend (React TypeScript)
- **Modern Stack**: Vite, TailwindCSS, Zustand, TanStack Query
- **Real-time Features**: WebSocket integration for live updates
- **Responsive Design**: Mobile-first approach with modern UI components

### Technology Stack

**Backend:**
- Java 21 + Spring Boot 3.2.1
- Spring WebFlux (reactive APIs)
- Spring Security + JWT
- PostgreSQL + Spring Data JPA
- Redis (caching + pub/sub)
- Apache Kafka (event-driven communication)
- OpenAPI/Swagger documentation

**Frontend:**
- React 18 + TypeScript
- Vite (build tool)
- TailwindCSS + Lucide Icons
- Zustand (state management)
- TanStack Query (data fetching)
- React Hook Form + Zod (forms & validation)

**DevOps:**
- Docker & Docker Compose
- GitHub Actions CI/CD
- Multi-stage builds
- Health checks and monitoring

## 🚀 Quick Start

### Prerequisites
- Java 21+
- Node.js 18+
- Docker & Docker Compose
- Maven 3.8+

### Development Setup

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd SynergySphere
   ```

2. **Start infrastructure services**
   ```bash
   docker-compose up -d postgres redis kafka zookeeper
   ```

3. **Run the backend**
   ```bash
   mvn clean install
   cd synergysphere-main
   mvn spring-boot:run
   ```

4. **Run the frontend**
   ```bash
   cd frontend
   npm install
   npm run dev
   ```

5. **Access the application**
   - Frontend: http://localhost:3000
   - Backend API: http://localhost:8080
   - API Documentation: http://localhost:8080/swagger-ui.html

### Production Deployment

1. **Build and run with Docker Compose**
   ```bash
   docker-compose up --build
   ```

2. **Access the application**
   - Application: http://localhost:8080
   - API Documentation: http://localhost:8080/swagger-ui.html

## 📁 Project Structure

```
SynergySphere/
├── synergysphere-domain/          # Domain layer (entities, value objects, events)
├── synergysphere-application/     # Application layer (use cases, ports)
├── synergysphere-infrastructure/  # Infrastructure layer (repositories, services)
├── synergysphere-interface/       # Interface layer (REST controllers, WebSocket)
├── synergysphere-main/           # Main application module
├── frontend/                     # React TypeScript frontend
├── .github/workflows/            # CI/CD pipelines
├── docker-compose.yml           # Docker services configuration
└── Dockerfile                   # Multi-stage Docker build
```

## 🔧 Configuration

### Database Configuration
The application uses PostgreSQL with the following default settings:
- Host: localhost (or postgres in Docker)
- Port: 5432
- Database: synergysphereDB
- Username: postgres
- Password: postgres@123

### JWT Configuration
- Access Token Expiration: 15 minutes
- Refresh Token Expiration: 24 hours
- Secret: Configurable via environment variables

### File Storage
- Default path: ./uploads
- Max file size: 10MB
- Supported formats: Images, documents, archives

## 🧪 Testing

### Backend Tests
```bash
mvn test
```

### Frontend Tests
```bash
cd frontend
npm run test
npm run lint
```

## 📚 API Documentation

The API is fully documented using OpenAPI/Swagger. Access the interactive documentation at:
- Development: http://localhost:8080/swagger-ui.html
- Production: https://your-domain.com/swagger-ui.html

### Key Endpoints

**Authentication:**
- `POST /api/auth/register` - User registration
- `POST /api/auth/login` - User login
- `POST /api/auth/refresh` - Token refresh

**Teams:**
- `POST /api/teams` - Create team
- `GET /api/teams` - List teams

**Projects:**
- `POST /api/projects` - Create project
- `GET /api/projects` - List projects

**Tasks:**
- `POST /api/tasks` - Create task
- `GET /api/tasks` - List tasks
- `PATCH /api/tasks/{id}/status` - Update task status

## 🔒 Security

- JWT-based authentication with access and refresh tokens
- Role-based access control (RBAC)
- CORS configuration for cross-origin requests
- Input validation and sanitization
- SQL injection prevention with JPA
- XSS protection with proper encoding

## 🚀 Deployment

### Docker Deployment
```bash
# Build and start all services
docker-compose up --build -d

# View logs
docker-compose logs -f synergysphere-app

# Stop services
docker-compose down
```

### Environment Variables
Key environment variables for production:
- `JWT_SECRET`: JWT signing secret
- `SPRING_DATASOURCE_URL`: Database connection URL
- `SPRING_DATASOURCE_USERNAME`: Database username
- `SPRING_DATASOURCE_PASSWORD`: Database password
- `SPRING_DATA_REDIS_HOST`: Redis host
- `SPRING_KAFKA_BOOTSTRAP_SERVERS`: Kafka servers

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🙏 Acknowledgments

- Spring Boot team for the excellent framework
- React team for the powerful frontend library
- All open-source contributors who made this project possible
