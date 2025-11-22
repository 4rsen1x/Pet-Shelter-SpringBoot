.PHONY: help build up down logs test clean db-shell load-data

help:
	@echo "Pet Shelter Management System - Docker Commands"
	@echo ""
	@echo "Available commands:"
	@echo "  make build       - Build Docker images"
	@echo "  make up          - Start application (build if needed)"
	@echo "  make down        - Stop application"
	@echo "  make logs        - View application logs"
	@echo "  make test        - Run all tests"
	@echo "  make clean       - Remove all containers and volumes"
	@echo "  make db-shell    - Access database shell"
	@echo "  make load-data   - Load sample data into database"

build:
	docker-compose build

up:
	docker-compose up --build

down:
	docker-compose down

logs:
	docker-compose logs -f app

test:
	docker build -f Dockerfile.test -t petshelter-test .
	docker run --rm petshelter-test

clean:
	docker-compose down -v
	docker rmi petshelter-app petshelter-test 2>/dev/null || true

db-shell:
	docker exec -it petshelter-db psql -U postgres -d petshelter

load-data:
	cat init-data.sql | docker exec -i petshelter-db psql -U postgres -d petshelter
	@echo "Sample data loaded successfully!"
