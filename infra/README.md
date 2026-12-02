# Infrastructure (Terraform): the `infra` branch

Terraform sets up AWS **and** deploys the app workloads (as Helm releases). Region: `ap-south-1`.

```
global/       one-time bootstrap: state bucket + lock table, ECR repos, GitHub OIDC role
stack/        root module shared by every environment
modules/      network · eks · data (RDS PostgreSQL + Redis) · s3-media · secrets ·
              platform (ALB controller, External Secrets) · app-release (one service via deploy/helm/kaamkaaj-service)
envs/<env>/   backend.hcl + env.tfvars (no secrets)
```

## First-time setup
```bash
cd infra/global
terraform init && terraform apply -var github_repo=<owner>/<repo>
# put the github_actions_role_arn output into the GitHub secret AWS_DEPLOY_ROLE_ARN

cd ../stack
terraform init -backend-config=../envs/dev/backend.hcl
terraform apply -var-file=../envs/dev/env.tfvars -var deploy_apps=false   # infra only; images don't exist yet
```
Then put the secret values into Secrets Manager (`kaamkaaj/dev/core-api`, which needs DB_USERNAME, DB_PASSWORD, WHATSAPP_*, RAZORPAY_*, …).

After that the `app-deploy` workflow pushes the first images, writes `/kaamkaaj/dev/<svc>/image_tag` to SSM, and runs the full apply.

## How each kind of change is deployed
| Change | Workflow | What Terraform does |
|---|---|---|
| App code (`develop` → dev, `main` → prod) | `app-deploy.yml` | CI builds `:<git-sha>`, pushes it to ECR, writes the SSM image tag, then `terraform apply` upgrades the Helm release |
| Config (`config` branch) | `config-deploy.yml` | Reads the **existing** image tag from SSM. The new ConfigMap content changes the checksum, which triggers a rolling restart. **No build.** |
| Infra (`infra` → dev/staging, `main` → prod) | `infra-plan-apply.yml` | Plans on PR, applies on merge |

Terraform is the only way to change workloads. Never `kubectl edit` them.

> Terraform isn't validated locally yet. Run `terraform fmt -recursive` and `terraform init -backend=false && terraform validate` in `stack/` once Terraform is installed, and check the module input names against the pinned versions (vpc ~> 6, eks ~> 21, iam ~> 6).
