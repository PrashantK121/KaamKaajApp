# Non-secret settings for prod.
env                 = "prod"
vpc_cidr            = "10.30.0.0/16"
azs                 = ["ap-south-1a", "ap-south-1b", "ap-south-1c"]
node_instance_types = ["t3.large"]
node_min            = 2
node_max            = 6
node_desired        = 3
db_instance_class   = "db.t4g.medium"
db_multi_az         = true
redis_node_type     = "cache.t4g.small"
app_replicas        = 2
domain              = "kaamkaaj.example"
ecr_registry        = "000000000000.dkr.ecr.ap-south-1.amazonaws.com"
