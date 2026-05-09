#!/bin/bash
awslocal s3 mb s3://reconcilex-transaction-logs
awslocal sqs create-queue --queue-name reconcilex-events-queue
echo "LocalStack initialized"
