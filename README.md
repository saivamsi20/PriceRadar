# PriceRadar

Needs JDK 25 and Docker. The Maven wrapper downloads Maven 3.10.3.

```sh
docker compose up -d
./mvnw -q verify
make run                        # app on :8080, health on 127.0.0.1:8081
./scripts/prove-boundaries.sh   # US-T001 [NEG] proof; restores the files it edits
```

Suggested commits on `chore/skeleton`:

1. `build: add parent pom, wrapper and module poms`
2. `feat(platform): add typed config and trace id filter`
3. `feat(app): add application, profiles and health`
4. `test(app): add module boundary and health tests`
5. `chore: add compose, make targets and docs`
