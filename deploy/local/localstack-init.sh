#!/bin/bash
# Local only: SNS topics + SQS queues (+ DLQs) + subscriptions. Mirrors infra/modules/messaging.
set -euo pipefail
ENV=local
declare -A SUBS=(
  [auth-events]="notification-service"
  [provider-events]="search-service payment-service notification-service"
  [catalog-events]="provider-service notification-service"
  [review-events]="search-service provider-service notification-service"
  [payment-events]="provider-service search-service notification-service"
)
for q in provider-service search-service payment-service notification-service; do
  awslocal sqs create-queue --queue-name kaamkaaj-$ENV-$q-dlq >/dev/null
  DLQ_ARN=$(awslocal sqs get-queue-attributes --queue-url http://localhost:4566/000000000000/kaamkaaj-$ENV-$q-dlq \
    --attribute-names QueueArn --query Attributes.QueueArn --output text)
  awslocal sqs create-queue --queue-name kaamkaaj-$ENV-$q \
    --attributes "{\"RedrivePolicy\":\"{\\\"deadLetterTargetArn\\\":\\\"$DLQ_ARN\\\",\\\"maxReceiveCount\\\":\\\"5\\\"}\"}" >/dev/null
done
for topic in "${!SUBS[@]}"; do
  TOPIC_ARN=$(awslocal sns create-topic --name kaamkaaj-$ENV-$topic --query TopicArn --output text)
  for q in ${SUBS[$topic]}; do
    awslocal sns subscribe --topic-arn "$TOPIC_ARN" --protocol sqs \
      --notification-endpoint arn:aws:sqs:ap-south-1:000000000000:kaamkaaj-$ENV-$q \
      --attributes RawMessageDelivery=true >/dev/null
  done
done
echo "KaamKaaj topics/queues ready"
