
# File Deduplication Service (Production-Ready Starter)

## Features
- Multipart file upload
- SHA-256 content hashing (streaming)
- Duplicate detection (Redis cache + PostgreSQL)
- Local file storage (pluggable to S3)
- Indexed lookup on hash

## Run
```bash
docker-compose up -d
mvn spring-boot:run
```

## API
POST /files/upload (multipart)
- file: binary

## Flow
Upload -> Hash -> Check Redis -> Check DB -> Store -> Cache

## Improvements
- S3 storage
- Chunk-based dedup
- Nginx LB
- Metrics + Prometheus
