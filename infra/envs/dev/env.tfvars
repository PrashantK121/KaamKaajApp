# Non-secret settings for dev. Secrets live in AWS Secrets Manager.
env          = "dev"
vpc_cidr     = "10.10.0.0/16"
azs          = ["ap-south-1a", "ap-south-1b"]
node_desired = 2
app_replicas = 1
domain       = "dev.kaamkaaj.example"                          # TODO: real domain
ecr_registry = "000000000000.dkr.ecr.ap-south-1.amazonaws.com" # TODO: your AWS account id
