# Database-per-service on ONE RDS instance:
#  - random password per service, stored in Secrets Manager kaamkaaj/<env>/<service>/db as DB_USERNAME/DB_PASSWORD
#    (picked up by External Secrets -> env vars of that service only)
#  - a Kubernetes Job (inside the VPC, RDS is private) creates the database, user and extensions idempotently.
terraform {
  required_providers {
    aws        = { source = "hashicorp/aws" }
    kubernetes = { source = "hashicorp/kubernetes" }
    random     = { source = "hashicorp/random" }
  }
}

variable "env" { type = string }
variable "namespace" { type = string }
variable "db_host" { type = string }
variable "master_secret_arn" { type = string }

variable "databases" {
  description = "service name => { db = database/user name, extensions = [..] }"
  type = map(object({
    db         = string
    extensions = list(string)
  }))
}

resource "random_password" "db" {
  for_each = var.databases
  length   = 32
  special  = false
}

resource "aws_secretsmanager_secret" "db" {
  for_each = var.databases
  name     = "kaamkaaj/${var.env}/${each.key}/db"
}

resource "aws_secretsmanager_secret_version" "db" {
  for_each  = var.databases
  secret_id = aws_secretsmanager_secret.db[each.key].id
  secret_string = jsonencode({
    DB_USERNAME = each.value.db
    DB_PASSWORD = random_password.db[each.key].result
  })
}

data "aws_secretsmanager_secret_version" "master" {
  secret_id = var.master_secret_arn
}

locals {
  master = jsondecode(data.aws_secretsmanager_secret_version.master.secret_string)
  sql = join("\n", [for svc, d in var.databases : <<-SQL
    SELECT 'CREATE ROLE ${d.db} LOGIN' WHERE NOT EXISTS (SELECT FROM pg_roles WHERE rolname = '${d.db}')\gexec
    ALTER ROLE ${d.db} PASSWORD '${random_password.db[svc].result}';
    SELECT 'CREATE DATABASE ${d.db} OWNER ${d.db}' WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = '${d.db}')\gexec
    \c ${d.db}
    %{for ext in d.extensions~}
    CREATE EXTENSION IF NOT EXISTS ${ext};
    %{endfor~}
    \c postgres
  SQL
  ])
}

resource "kubernetes_namespace_v1" "app" {
  metadata {
    name = var.namespace
  }
}

resource "kubernetes_secret_v1" "db_init" {
  metadata {
    name      = "db-init"
    namespace = kubernetes_namespace_v1.app.metadata[0].name
  }
  data = {
    PGPASSWORD = local.master.password
    "init.sql" = local.sql
  }
}

resource "kubernetes_job_v1" "db_init" {
  metadata {
    # New name whenever the SQL changes, so the job re-runs (it is idempotent).
    name      = "db-init-${substr(sha256(local.sql), 0, 8)}"
    namespace = kubernetes_namespace_v1.app.metadata[0].name
  }
  spec {
    backoff_limit              = 3
    ttl_seconds_after_finished = 3600
    template {
      metadata {}
      spec {
        restart_policy = "Never"
        container {
          name    = "psql"
          image   = "postgres:17-alpine"
          command = ["psql", "-v", "ON_ERROR_STOP=1", "-h", var.db_host, "-U", local.master.username, "-d", "postgres", "-f", "/sql/init.sql"]
          env {
            name = "PGPASSWORD"
            value_from {
              secret_key_ref {
                name = kubernetes_secret_v1.db_init.metadata[0].name
                key  = "PGPASSWORD"
              }
            }
          }
          env {
            name  = "PGSSLMODE"
            value = "require"
          }
          volume_mount {
            name       = "sql"
            mount_path = "/sql"
          }
        }
        volume {
          name = "sql"
          secret {
            secret_name = kubernetes_secret_v1.db_init.metadata[0].name
            items {
              key  = "init.sql"
              path = "init.sql"
            }
          }
        }
      }
    }
  }
  wait_for_completion = true
  timeouts {
    create = "5m"
  }
}

output "namespace" {
  value = kubernetes_namespace_v1.app.metadata[0].name
}

output "db_secret_names" {
  value = { for k, s in aws_secretsmanager_secret.db : k => s.name }
}

output "db_secret_arns" {
  value = [for s in aws_secretsmanager_secret.db : s.arn]
}
