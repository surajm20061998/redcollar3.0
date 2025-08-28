echo "🚀 Starting MinIO with docker-compose..."
docker compose -f docker-compose.minio.yml up -d

echo "⏳ Waiting 10 seconds to let MinIO initialize..."
sleep 10

echo "📦 Starting InfluxDB..."
docker run -d \
  --name influxdb \
  -p 8086:8086 \
  -e DOCKER_INFLUXDB_INIT_MODE=setup \
  -e DOCKER_INFLUXDB_INIT_USERNAME=admin \
  -e DOCKER_INFLUXDB_INIT_PASSWORD=admin12345 \
  -e DOCKER_INFLUXDB_INIT_ORG=red-collar \
  -e DOCKER_INFLUXDB_INIT_BUCKET=clothing_orders \
  -e DOCKER_INFLUXDB_INIT_ADMIN_TOKEN=REPLACE_WITH_TOKEN \
  influxdb:2.7