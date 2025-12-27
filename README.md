# Files Processor Kinetic 🚀

**Asynchronous multi-threaded file processing system with REST API**

[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.2-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Java](https://img.shields.io/badge/Java-17-blue.svg)](https://openjdk.org/)
[![Docker](https://img.shields.io/badge/Docker-Ready-blue.svg)](https://www.docker.com/)

---

## 🎯 What is this?

A Spring Boot application that processes text files **in parallel** using multiple worker threads. Built to demonstrate enterprise patterns and best practices.

### Key Features

✅ **Multi-threaded processing** - Process files 4x faster with parallel workers  
✅ **Real-time progress** - Track completion percentage and estimated time  
✅ **Process control** - Start, stop, pause, resume operations  
✅ **Detailed analytics** - Word count, line count, most frequent words  
✅ **Docker ready** - Deploy with single command  
✅ **Full observability** - Detailed logs showing thread activity!!!  

---

## ⚡ Quick Start

### Option 1: Docker (Recommended)

```bash
# 1. Put your .txt files in the input/ folder
# 2. Start the application
docker-compose up -d

# 3. Access Swagger UI
open http://localhost:8080/swagger-ui.html
```

### Option 2: Local Development

```bash
# 1. Build and run
./gradlew bootRun

# 2. Access the API
open http://localhost:8080/swagger-ui.html
```

---

## 📖 Usage Example

### 1️⃣ Start Processing Files

```bash
POST http://localhost:8080/process/start
Content-Type: application/json

{
  "fileType": "TXT",
  "inputFolder": "input"
}
```

**Response:**
```json
{
  "processId": "550e8400-e29b-41d4-a716-446655440000",
  "message": "Process started successfully",
  "status": "RUNNING"
}
```

### 2️⃣ Check Progress

```bash
GET http://localhost:8080/process/status/{processId}
```

**Response:**
```json
{
  "processId": "550e8400-e29b-41d4-a716-446655440000",
  "status": "RUNNING",
  "progress": {
    "totalFiles": 10,
    "processedFiles": 7,
    "percentage": 70
  },
  "estimatedCompletion": "2025-12-26T20:00:15Z",
  "results": {
    "totalWords": 3450,
    "totalLines": 567,
    "mostFrequentWords": ["the", "and", "to"],
    "filesProcessed": ["doc1.txt", "doc2.txt", ...]
  }
}
```

### 3️⃣ Get Detailed Results

```bash
GET http://localhost:8080/process/results/{processId}
```

**Response:**
```json
{
  "files": [
    {
      "fileName": "doc1.txt",
      "success": true,
      "totalWords": 234,
      "totalLines": 45,
      "mostFrequentWords": ["word1", "word2", "word3"]
    }
  ]
}
```

---

## 🏗️ Architecture

### Multi-Threading Design

```
Input Folder (10 files)
        ↓
   BlockingQueue
        ↓
   ┌────┴────┬────┬────┐
   ↓         ↓    ↓    ↓
Worker #1  #2   #3   #4  (Parallel processing)
   ↓         ↓    ↓    ↓
   └────┬────┴────┴────┘
        ↓
   Database (Results)
```

### State Pattern

Process lifecycle managed through clean state transitions:

```
PENDING → START → RUNNING → COMPLETE → COMPLETED
                     ↓
                   PAUSE → PAUSED → RESUME → RUNNING
                     ↓
                   STOP → STOPPED
```

### Technology Stack

- **Backend**: Spring Boot 3.3.2 + Java 17
- **Database**: H2 (development) / PostgreSQL (production)
- **API Docs**: OpenAPI 3 / Swagger
- **Build**: Gradle 8.x
- **Deployment**: Docker + Docker Compose
- **Testing**: JUnit 5 + Mockito

---

## 📊 Observability

### Thread Activity Logs

When processing files, you'll see detailed logs like:

```log
🔧 Created thread pool with 4 workers for 10 files
🚀 [Worker #1] Started for process abc123
📄 [Worker #1] Picked file: doc1.txt from queue (remaining: ~9)
✔️  [Worker #1] Completed: doc1.txt in 45ms | Progress: 1/10 (10%) | Words: 234
📄 [Worker #2] Picked file: doc2.txt from queue (remaining: ~8)
✅ [Worker #4] Finished - Processed 3 files in 156ms
🎉 All 4 workers completed for process abc123
```

### Health Monitoring

```bash
# Application health
curl http://localhost:8080/actuator/health

# Docker container health
docker ps  # Shows health status
```

---

## ⚙️ Configuration

### Adjust Worker Pool Size

**application.yml:**
```yaml
processing:
  number-of-workers: 4  # Increase for more parallelism
  file-processing-delay-ms: 100
```

**Environment variable:**
```bash
PROCESSING_NUMBER_OF_WORKERS=8 ./gradlew bootRun
```

**Docker:**
```yaml
# docker-compose.yml
environment:
  - PROCESSING_NUMBER_OF_WORKERS=8
```

---

## 🧪 Testing

```bash
# Run all tests
./gradlew test

# Run specific test suite
./gradlew test --tests ProcessServiceImplTest

# Current status: 15/15 tests passing ✅
```

---

## 🐳 Docker Deployment

### Build Image

```bash
# Windows
.\docker-build.bat

# Linux/Mac
./docker-build.sh
```

### Run with Compose

```bash
# Start services
docker-compose up -d

# View logs (see multi-threading in action!)
docker-compose logs -f

# Stop services
docker-compose down
```

### Production Configuration

Uncomment PostgreSQL section in `docker-compose.yml` for production use.

---

## 📚 API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/process/start` | Start new processing job |
| `GET` | `/process/status/{id}` | Get status with progress |
| `GET` | `/process/results/{id}` | Get detailed file results |
| `POST` | `/process/stop/{id}` | Stop running process |
| `POST` | `/process/pause/{id}` | Pause process |
| `POST` | `/process/resume/{id}` | Resume paused process |
| `GET` | `/process/list` | List all processes |
| `GET` | `/process/history/{id}` | Activity audit log |

**Full documentation:** http://localhost:8080/swagger-ui.html

---

## 🎨 Design Patterns Used

1. **State Pattern** - Process lifecycle management
2. **Strategy Pattern** - File processor selection
3. **Repository Pattern** - Data access abstraction
4. **Template Method** - Abstract state behavior
5. **Dependency Injection** - Spring IoC
6. **Factory Pattern** - StateFactory and FileProcessorFactory

---

## 📁 Project Structure

```
src/main/java/com/kinetic/filesprocessorkinetic/
├── config/          # Async, OpenAPI, Database config
├── controller/      # REST endpoints
├── domain/          # JPA entities
├── dto/             # Request/Response objects
├── exception/       # Error handling
├── repository/      # Data access layer
├── service/         # Business logic
├── state/           # State pattern implementation
├── strategy/        # File processing + async executor
└── validation/      # Custom validators
```

---

## 📖 Documentation

- **[HELP.md](HELP.md)** - Comprehensive technical guide
- **[DOCKER.md](DOCKER.md)** - Docker usage and deployment
- **Swagger UI** - http://localhost:8080/swagger-ui.html

---

## 🤝 Support

For questions or issues, please contact the development team.

---

## 📄 License

Proprietary - Technical Challenge Project

---

**Made with ❤️ and lots of ☕**
