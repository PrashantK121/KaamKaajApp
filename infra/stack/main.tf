locals {
  name       = "kaamkaaj-${var.env}"
  namespace  = "kaamkaaj"
  chart_path = "${path.module}/../../deploy/helm/kaamkaaj-service"
  values_dir = "${path.module}/../../deploy/helm/values"

  # ---- Microservices catalogue (single source for releases, IAM, secrets, DBs) ----
  # db:     database/user name on the shared RDS instance (null = no database)
  # topic:  SNS topic the service publishes to; queue: SQS queue it consumes (see modules/messaging)
  # public: exposed through the ALB ingress (only the gateway and the admin web app)
  services = {
    "api-gateway"          = { db = null, extensions = [], topic = null, queue = false, public = true, host = "api" }
    "auth-service"         = { db = "auth", extensions = ["pgcrypto"], topic = "auth-events", queue = false, public = false, host = "" }
    "provider-service"     = { db = "provider", extensions = ["pgcrypto"], topic = "provider-events", queue = true, public = false, host = "" }
    "catalog-service"      = { db = "catalog", extensions = ["pgcrypto"], topic = "catalog-events", queue = false, public = false, host = "" }
    "search-service"       = { db = "search", extensions = ["postgis"], topic = null, queue = true, public = false, host = "" }
    "review-service"       = { db = "review", extensions = ["pgcrypto"], topic = "review-events", queue = false, public = false, host = "" }
    "payment-service"      = { db = "payment", extensions = ["pgcrypto"], topic = "payment-events", queue = true, public = false, host = "" }
    "notification-service" = { db = null, extensions = [], topic = null, queue = true, public = false, host = "" }
    "ai-service"           = { db = null, extensions = [], topic = null, queue = false, public = false, host = "" }
  }

  # Event routing: topic => consumers. Keep in sync with Events.java and deploy/local/localstack-init.sh.
  subscriptions = {
    "auth-events"     = ["notification-service"]
    "provider-events" = ["search-service", "payment-service", "notification-service"]
    "catalog-events"  = ["provider-service", "notification-service"]
    "review-events"   = ["search-service", "provider-service", "notification-service"]
    "payment-events"  = ["provider-service", "search-service", "notification-service"]
  }

  java_services = [for k, _ in local.services : k if k != "ai-service"]
  databases     = { for k, s in local.services : k => { db = s.db, extensions = s.extensions } if s.db != null }
}

module "network" {
  source             = "../modules/network"
  name               = local.name
  cidr               = var.vpc_cidr
  azs                = var.azs
  single_nat_gateway = var.env != "prod"
}

module "eks" {
  source              = "../modules/eks"
  name                = local.name
  kubernetes_version  = var.kubernetes_version
  vpc_id              = module.network.vpc_id
  subnet_ids          = module.network.private_subnet_ids
  node_instance_types = var.node_instance_types
  node_min            = var.node_min
  node_max            = var.node_max
  node_desired        = var.node_desired
}

module "data" {
  source                    = "../modules/data"
  name                      = local.name
  vpc_id                    = module.network.vpc_id
  subnet_ids                = module.network.private_subnet_ids
  allowed_security_group_id = module.eks.node_security_group_id
  db_instance_class         = var.db_instance_class
  db_multi_az               = var.db_multi_az
  redis_node_type           = var.redis_node_type
}

module "media" {
  source      = "../modules/s3-media"
  bucket_name = "${local.name}-media"
}

module "messaging" {
  source        = "../modules/messaging"
  env           = var.env
  subscriptions = local.subscriptions
}

module "secrets" {
  source   = "../modules/secrets"
  env      = var.env
  services = local.java_services
}

module "platform" {
  source            = "../modules/platform"
  cluster_name      = module.eks.cluster_name
  vpc_id            = module.network.vpc_id
  region            = var.region
  oidc_provider_arn = module.eks.oidc_provider_arn
  secret_arns       = concat(module.secrets.secret_arns, module.db_init.db_secret_arns)
}

module "db_init" {
  source            = "../modules/db-init"
  depends_on        = [module.eks]
  env               = var.env
  namespace         = local.namespace
  db_host           = module.data.db_endpoint
  master_secret_arn = module.data.db_master_secret_arn
  databases         = local.databases
}

# ---- Per-service IAM (IRSA): each service may publish only to its own topic and read only its own queue ----
data "aws_iam_policy_document" "svc" {
  for_each = local.services

  statement {
    sid       = "Baseline" # keeps the document non-empty for services with no AWS access
    actions   = ["sts:GetCallerIdentity"]
    resources = ["*"]
  }

  dynamic "statement" {
    for_each = each.value.topic == null ? [] : [each.value.topic]
    content {
      sid       = "PublishOwnTopic"
      actions   = ["sns:Publish", "sns:GetTopicAttributes", "sns:ListTopics", "sns:CreateTopic"]
      resources = [module.messaging.topic_arns[statement.value]]
    }
  }

  dynamic "statement" {
    for_each = each.value.queue ? [each.key] : []
    content {
      sid = "ConsumeOwnQueue"
      actions = ["sqs:ReceiveMessage", "sqs:DeleteMessage", "sqs:ChangeMessageVisibility",
      "sqs:GetQueueUrl", "sqs:GetQueueAttributes"]
      resources = [module.messaging.queue_arns[statement.value]]
    }
  }

  dynamic "statement" {
    for_each = each.key == "ai-service" ? [1] : []
    content {
      sid       = "VoiceAi"
      actions   = ["bedrock:InvokeModel", "bedrock:InvokeModelWithResponseStream", "transcribe:StartStreamTranscription", "transcribe:StartTranscriptionJob", "transcribe:GetTranscriptionJob", "polly:SynthesizeSpeech"]
      resources = ["*"]
    }
  }

  dynamic "statement" {
    for_each = each.key == "ai-service" || each.key == "provider-service" ? [1] : []
    content {
      sid       = "Media"
      actions   = ["s3:GetObject", "s3:PutObject"]
      resources = ["${module.media.bucket_arn}/*"]
    }
  }
}

resource "aws_iam_policy" "svc" {
  for_each = local.services
  name     = "${local.name}-${each.key}"
  policy   = data.aws_iam_policy_document.svc[each.key].json
}

module "irsa" {
  source   = "terraform-aws-modules/iam/aws//modules/iam-role-for-service-accounts"
  version  = "~> 6.0"
  for_each = local.services

  name     = "${local.name}-${each.key}"
  policies = { svc = aws_iam_policy.svc[each.key].arn }
  oidc_providers = {
    main = {
      provider_arn               = module.eks.oidc_provider_arn
      namespace_service_accounts = ["${local.namespace}:${each.key}"]
    }
  }
}

# ---- Workloads: one Helm release per microservice ----
module "service" {
  source     = "../modules/app-release"
  for_each   = var.deploy_apps ? local.services : {}
  depends_on = [module.platform, module.db_init]

  env                      = var.env
  service                  = each.key
  namespace                = local.namespace
  chart_path               = local.chart_path
  values_file              = "${local.values_dir}/${each.key}.yaml"
  config_file              = "${var.config_dir}/${var.env}/${each.key}.yml"
  image_repository         = "${var.ecr_registry}/kaamkaaj/${each.key}"
  ingress_host             = each.value.public ? "${each.value.host}.${var.domain}" : ""
  replicas                 = var.app_replicas
  service_account_role_arn = module.irsa[each.key].arn
  secret_keys = each.key == "ai-service" ? [] : concat(
    ["kaamkaaj/${var.env}/${each.key}"],
    each.value.db == null ? [] : ["kaamkaaj/${var.env}/${each.key}/db"],
  )
  env_vars = merge(
    each.value.db == null ? {} : { DB_URL = "jdbc:postgresql://${module.data.db_endpoint}:5432/${each.value.db}?sslmode=require" },
    each.key == "auth-service" ? { REDIS_HOST = module.data.redis_endpoint } : {},
  )
}

module "admin" {
  source     = "../modules/app-release"
  count      = var.deploy_apps ? 1 : 0
  depends_on = [module.platform, module.db_init]

  env              = var.env
  service          = "admin"
  namespace        = local.namespace
  chart_path       = local.chart_path
  values_file      = "${local.values_dir}/admin.yaml"
  image_repository = "${var.ecr_registry}/kaamkaaj/admin"
  ingress_host     = "admin.${var.domain}"
  replicas         = 1
}
