## What & why

<!-- Short description and link to issue -->

## Lane
- [ ] App code (`feature/*` → `develop`)
- [ ] Infra (`infra/*` → `infra`)
- [ ] Config (`config/*` → `config`) — no secrets, keys already exist in code with defaults

## Checklist
- [ ] Tests / lint pass for touched parts (see CLAUDE.md)
- [ ] `docs/api/openapi.yaml` updated (if API changed)
- [ ] New tunables are properties with defaults + listed in `docs/CONFIG_MANAGEMENT.md`
- [ ] User-facing strings added to `hi.json` and `en.json`
- [ ] ADR added for significant decisions
