# Docker Commands Reference

## Build and Run

### Using Docker directly
```bash
# Build the image
docker build -t files-processor-kinetic:latest .

# Run the container
docker run -d \
  --name files-processor \
  -p 8080:8080 \
  -v ./input:/app/input:ro \
  files-processor-kinetic:latest

# View logs
docker logs -f files-processor

# Stop container
docker stop files-processor

# Remove container
docker rm files-processor
```

### Using Docker Compose (Recommended)
```bash
# Start all services
docker-compose up -d

# View logs
docker-compose logs -f

# Stop all services
docker-compose down

# Rebuild and restart
docker-compose up -d --build

# View service status
docker-compose ps
```

## Testing the Application

Once running, access:
- **API**: http://localhost:8080
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **H2 Console**: http://localhost:8080/h2-console (if enabled)

Test the API:
```bash
# Start a process
curl -X POST http://localhost:8080/process/start \
  -H "Content-Type: application/json" \
  -d '{
    "fileType": "TXT",
    "inputFolder": "/app/input"
  }'

# Get status
curl http://localhost:8080/process/status/{process-id}
```

## Environment Variables

Key environment variables you can customize in `docker-compose.yml`:

| Variable | Default | Description |
|----------|---------|-------------|
| `SPRING_PROFILES_ACTIVE` | `prod` | Spring profile |
| `PROCESSING_NUMBER_OF_WORKERS` | `4` | Number of parallel workers |
| `PROCESSING_FILE_PROCESSING_DELAY_MS` | `100` | Delay between file processing |

## Volume Mounting

The `./input` folder is mounted to `/app/input` in the container:
- Place your `.txt` files in the `input/` directory
- Use path `/app/input` when making API requests

## Production Deployment

For production, consider:

1. **Use PostgreSQL** instead of H2 (uncomment section in docker-compose.yml)
2. **Disable H2 console**: Set `SPRING_H2_CONSOLE_ENABLED=false`
3. **Configure resource limits**:
   ```yaml
   deploy:
     resources:
       limits:
         cpus: '2'
         memory: 1G
       reservations:
         memory: 512M
   ```
4. **Use secrets** for sensitive data instead of plain environment variables
5. **Enable SSL/TLS** with a reverse proxy (nginx, traefik)

## Troubleshooting

```bash
# Check container health
docker inspect files-processor | grep -A 10 Health

# Enter container shell
docker exec -it files-processor sh

# View application logs
docker logs files-processor --tail 100 -f

# Restart container
docker-compose restart files-processor
```
