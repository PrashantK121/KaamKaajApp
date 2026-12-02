output "cluster_name" { value = module.eks.cluster_name }
output "db_endpoint" { value = module.data.db_endpoint }
output "redis_endpoint" { value = module.data.redis_endpoint }
output "media_bucket" { value = module.media.bucket_name }
output "sns_topics" { value = module.messaging.topic_arns }
output "sqs_queues" { value = module.messaging.queue_arns }
