.PHONY: up up-mail down verify run

up:
	docker compose up -d --wait

up-mail:
	docker compose --profile mail up -d --wait

down:
	docker compose --profile mail down

verify:
	./mvnw -q verify

run: up
	./mvnw -q -DskipTests install
	set -a; [ ! -f .env ] || . ./.env; set +a; ./mvnw -pl app spring-boot:run -Dspring-boot.run.profiles=local
