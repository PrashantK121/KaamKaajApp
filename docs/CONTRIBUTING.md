# Contributing

1. Pick the right lane (see `BRANCHING.md`): `feature/*` from `develop`, `infra/*` from `infra`, `config/*` from `config`.
2. Conventional Commits: `feat(search-service): add geo search endpoint`.
3. Before opening a PR, run the checks for what you touched (commands in `CLAUDE.md`).
4. API changes → update `docs/api/openapi.yaml` in the same PR.
5. New tunable → property with default + entry in `CONFIG_MANAGEMENT.md`.
6. Big decision → new ADR in `docs/adr/` (copy the format of an existing one).
7. User-facing text → i18n keys in Hindi and English.
