locals {
  name       = "kaamkaaj-${var.env}"
  namespace  = "kaamkaaj"
  chart_path = "${path.module}/../../deploy/helm/kaamkaaj-service"
  values_dir = "${path.module}/../../deploy/helm/values"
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

module "secrets" {
  source = "../modules/secrets"
  env    = var.env
}

module "platform" {
  source            = "../modules/platform"
  cluster_name      = module.eks.cluster_name
  vpc_id            = module.network.vpc_id
  region            = var.region
  oidc_provider_arn = module.eks.oidc_provider_arn
  secret_arns       = concat(module.secrets.secret_arns, [module.data.db_master_secret_arn])
}

# IRSA for ai-service: Bedrock, Transcribe, Polly, voice clips in the media bucket.
data "aws_iam_policy_document" "ai" {
  statement {
    actions   = ["bedrock:InvokeModel", "bedrock:InvokeModelWithResponseStream"]
    resources = ["*"]
  }
  statement {
    actions = [
      "transcribe:StartStreamTranscription",
      "transcribe:StartTranscriptionJob",
      "transcribe:GetTranscriptionJob",
      "polly:SynthesizeSpeech",
    ]
    resources = ["*"]
  }
  statement {
    actions   = ["s3:GetObject", "s3:PutObject"]
    resources = ["${module.media.bucket_arn}/voice/*"]
  }
}

resource "aws_iam_policy" "ai" {
  name   = "${local.name}-ai-service"
  policy = data.aws_iam_policy_document.ai.json
}

module "ai_irsa" {
  source  = "terraform-aws-modules/iam/aws//modules/iam-role-for-service-accounts"
  version = "~> 6.0"

  name     = "${local.name}-ai-service"
  policies = { ai = aws_iam_policy.ai.arn }
  oidc_providers = {
    main = {
      provider_arn               = module.eks.oidc_provider_arn
      namespace_service_accounts = ["${local.namespace}:ai-service"]
    }
  }
}

module "core_api" {
  count      = var.deploy_apps ? 1 : 0
  source     = "../modules/app-release"
  depends_on = [module.platform]

  env              = var.env
  service          = "core-api"
  namespace        = local.namespace
  chart_path       = local.chart_path
  values_file      = "${local.values_dir}/core-api.yaml"
  config_file      = "${var.config_dir}/${var.env}/core-api.yml"
  image_repository = "${var.ecr_registry}/kaamkaaj/core-api"
  ingress_host     = "api.${var.domain}"
  replicas         = var.app_replicas
  env_vars = {
    DB_URL     = "jdbc:postgresql://${module.data.db_endpoint}:5432/kaamkaaj"
    REDIS_HOST = module.data.redis_endpoint
  }
}

module "ai_service" {
  count      = var.deploy_apps ? 1 : 0
  source     = "../modules/app-release"
  depends_on = [module.platform]

  env                      = var.env
  service                  = "ai-service"
  namespace                = local.namespace
  chart_path               = local.chart_path
  values_file              = "${local.values_dir}/ai-service.yaml"
  config_file              = "${var.config_dir}/${var.env}/ai-service.yml"
  image_repository         = "${var.ecr_registry}/kaamkaaj/ai-service"
  ingress_host             = "api.${var.domain}"
  replicas                 = var.app_replicas
  service_account_role_arn = module.ai_irsa.arn
}

module "admin" {
  count      = var.deploy_apps ? 1 : 0
  source     = "../modules/app-release"
  depends_on = [module.platform]

  env              = var.env
  service          = "admin"
  namespace        = local.namespace
  chart_path       = local.chart_path
  values_file      = "${local.values_dir}/admin.yaml"
  image_repository = "${var.ecr_registry}/kaamkaaj/admin"
  ingress_host     = "admin.${var.domain}"
  replicas         = 1
}
