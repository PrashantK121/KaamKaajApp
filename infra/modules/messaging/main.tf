# SNS topic per producing service, SQS queue (+ DLQ) per consuming service, raw-delivery subscriptions.
# Mirrors deploy/local/localstack-init.sh and the event catalogue in services/libs/common-events (Events.java).
variable "env" { type = string }

variable "subscriptions" {
  description = "topic name (without prefix) => list of consumer services"
  type        = map(list(string))
}

variable "max_receive_count" {
  type    = number
  default = 5
}

locals {
  prefix    = "kaamkaaj-${var.env}"
  consumers = toset(flatten(values(var.subscriptions)))
  pairs = merge([
    for topic, queues in var.subscriptions : { for q in queues : "${topic}|${q}" => { topic = topic, queue = q } }
  ]...)
}

resource "aws_sns_topic" "this" {
  for_each = var.subscriptions
  name     = "${local.prefix}-${each.key}"
}

resource "aws_sqs_queue" "dlq" {
  for_each                  = local.consumers
  name                      = "${local.prefix}-${each.key}-dlq"
  message_retention_seconds = 1209600 # 14 days
}

resource "aws_sqs_queue" "this" {
  for_each                   = local.consumers
  name                       = "${local.prefix}-${each.key}"
  visibility_timeout_seconds = 60
  redrive_policy = jsonencode({
    deadLetterTargetArn = aws_sqs_queue.dlq[each.key].arn
    maxReceiveCount     = var.max_receive_count
  })
}

data "aws_iam_policy_document" "queue" {
  for_each = local.consumers
  statement {
    actions   = ["sqs:SendMessage"]
    resources = [aws_sqs_queue.this[each.key].arn]
    principals {
      type        = "Service"
      identifiers = ["sns.amazonaws.com"]
    }
    condition {
      test     = "ArnEquals"
      variable = "aws:SourceArn"
      values   = [for t, qs in var.subscriptions : aws_sns_topic.this[t].arn if contains(qs, each.key)]
    }
  }
}

resource "aws_sqs_queue_policy" "this" {
  for_each  = local.consumers
  queue_url = aws_sqs_queue.this[each.key].id
  policy    = data.aws_iam_policy_document.queue[each.key].json
}

resource "aws_sns_topic_subscription" "this" {
  for_each             = local.pairs
  topic_arn            = aws_sns_topic.this[each.value.topic].arn
  protocol             = "sqs"
  endpoint             = aws_sqs_queue.this[each.value.queue].arn
  raw_message_delivery = true
}

output "topic_arns" {
  value = { for k, t in aws_sns_topic.this : k => t.arn }
}

output "queue_arns" {
  value = { for k, q in aws_sqs_queue.this : k => q.arn }
}
