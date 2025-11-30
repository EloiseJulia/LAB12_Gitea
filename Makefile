ifneq (,$(wildcard .env))
include .env
export
endif

.PHONY: up down restart logs status shell admin clean

up:
	docker compose up -d

restart: down up

down:
	docker compose down

logs:
	docker compose logs -f gitea

status:
	docker compose ps

shell:
	docker compose exec gitea sh

admin:
	@if [ -z "$(GITEA_ADMIN_USERNAME)" ]; then echo "Missing admin vars in .env"; exit 1; fi
	docker compose exec gitea gitea admin user create \
	  --username "$(GITEA_ADMIN_USERNAME)" \
	  --password "$(GITEA_ADMIN_PASSWORD)" \
	  --email "$(GITEA_ADMIN_EMAIL)" \
	  --full-name "$(GITEA_ADMIN_FULL_NAME)" \
	  --must-change-password=false \
	  --admin || true

clean:
	docker compose down -v
	rm -rf docker/gitea/* docker/postgres/*
