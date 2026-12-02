# Runtime configuration (`config` branch)

`config/<env>/<service>.yml` → rendered into a Kubernetes ConfigMap by the Helm chart → mounted into the pod.
A change rolls the pods (checksum annotation) **without rebuilding images**.

- Edit on a `config/<change>` branch → PR into `config` → `config-deploy.yml` applies dev/staging automatically, prod after approval.
- **Never put secrets here.** Secrets: AWS Secrets Manager → External Secrets Operator.
- New keys must first exist (with a default) in the service code. See `docs/CONFIG_MANAGEMENT.md`.
