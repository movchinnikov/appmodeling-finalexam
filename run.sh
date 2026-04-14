#!/bin/bash
set -e

echo "Starting Hospital Management System..."

# Tear down any existing containers and wipe old volumes to ensure a clean database init
echo "Cleaning up old volumes..."
docker-compose down -v

# Run docker-compose and build all images
docker-compose up -d --build

echo "Containers are starting up."
echo "Note: Flyway migrations are configured within the Spring Boot applications."
echo "They will automatically apply the V1__init.sql schemas when each service starts."
echo ""
echo "Identity Service: http://localhost:19081/swagger-ui.html"
echo "Clinical Service: http://localhost:19082/swagger-ui.html"
echo "Scheduling Service: http://localhost:19083/swagger-ui.html"
echo "Gateway UI: http://localhost:19080/"
