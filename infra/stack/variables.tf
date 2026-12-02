variable "env" { type = string }

variable "region" {
  type    = string
  default = "ap-south-1"
}

variable "vpc_cidr" { type = string }
variable "azs" { type = list(string) }

variable "kubernetes_version" {
  type    = string
  default = "1.34"
}

variable "node_instance_types" {
  type    = list(string)
  default = ["t3.medium"]
}

variable "node_min" {
  type    = number
  default = 1
}

variable "node_max" {
  type    = number
  default = 3
}

variable "node_desired" {
  type    = number
  default = 2
}

variable "db_instance_class" {
  type    = string
  default = "db.t4g.micro"
}

variable "db_multi_az" {
  type    = bool
  default = false
}

variable "redis_node_type" {
  type    = string
  default = "cache.t4g.micro"
}

variable "app_replicas" {
  type    = number
  default = 2
}

variable "domain" {
  description = "Base domain, e.g. dev.kaamkaaj.in"
  type        = string
}

variable "ecr_registry" {
  description = "<account>.dkr.ecr.ap-south-1.amazonaws.com"
  type        = string
}

variable "config_dir" {
  description = "Directory holding <env>/<service>.yml — CI checks it out from the config branch"
  type        = string
  default     = "../../config"
}

variable "deploy_apps" {
  description = "false for the very first apply (before images / SSM image tags exist)"
  type        = bool
  default     = true
}
