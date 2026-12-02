# Deploys one KaamKaaj service with the generic Helm chart (deploy/helm/kaamkaaj-service).
#  - Image tag is read from SSM (/kaamkaaj/<env>/<service>/image_tag), written by the app-deploy workflow.
#    => config-only deploys reuse the running tag: NO rebuild.
#  - Config is the content of config/<env>/<service>.yml (config branch) -> ConfigMap; the chart puts its
#    sha256 on the pod template, so a change triggers a rolling restart.
terraform {
  required_providers {
    aws  = { source = "hashicorp/aws" }
    helm = { source = "hashicorp/helm" }
  }
}

variable "env" { type = string }
variable "service" { type = string }
variable "namespace" { type = string }
variable "chart_path" { type = string }
variable "values_file" { type = string }
variable "config_file" {
  description = "Path to config/<env>/<service>.yml, or null for services without runtime config"
  type        = string
  default     = null
}
variable "image_repository" { type = string }
variable "ingress_host" {
  type    = string
  default = ""
}
variable "replicas" {
  type    = number
  default = 2
}
variable "service_account_role_arn" {
  type    = string
  default = ""
}
variable "secret_keys" {
  description = "Secrets Manager secret names synced into the pod's env (External Secrets)"
  type        = list(string)
  default     = []
}
variable "env_vars" {
  type    = map(string)
  default = {}
}

data "aws_ssm_parameter" "image_tag" {
  name = "/kaamkaaj/${var.env}/${var.service}/image_tag"
}

locals {
  config_content = var.config_file == null ? "" : file(var.config_file)
}

resource "helm_release" "this" {
  name      = var.service
  namespace = var.namespace
  chart     = var.chart_path
  values = [
    file(var.values_file),
    yamlencode({
      replicaCount   = var.replicas
      image          = { repository = var.image_repository, tag = nonsensitive(data.aws_ssm_parameter.image_tag.value) }
      config         = { content = local.config_content }
      externalSecret = { remoteKeys = var.secret_keys }
      serviceAccount = { roleArn = var.service_account_role_arn }
      ingress        = { host = var.ingress_host }
      env            = var.env_vars
    }),
  ]
  atomic  = true
  timeout = 600
}

output "config_checksum" {
  value = sha256(local.config_content)
}
