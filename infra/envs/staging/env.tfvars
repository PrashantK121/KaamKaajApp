# Non-secret settings for staging.
env          = "staging"
vpc_cidr     = "10.20.0.0/16"
azs          = ["ap-south-1a", "ap-south-1b"]
app_replicas = 2
domain       = "staging.kaamkaaj.example"
ecr_registry = "000000000000.dkr.ecr.ap-south-1.amazonaws.com"
