# core-api (Spring Boot 4 · Java 25)

Core business logic for KaamKaaj. Package-by-feature under `com.kaamkaaj.core`:
`auth · provider · consumer · catalog · search · rating · contact · subscription · notification · admin · common`.

```bash
docker compose up -d postgres redis   # from repo root
mvn spring-boot:run                    # http://localhost:8080/actuator/health
mvn verify                             # tests
```

- Tunables: `common/config/KaamkaajProperties` (prefix `kaamkaaj.*`). Defaults in `application.yml`; per-env values come from the mounted ConfigMap — no rebuild needed. See `docs/CONFIG_MANAGEMENT.md`.
- Schema: Flyway migrations in `src/main/resources/db/migration` (PostGIS required).
