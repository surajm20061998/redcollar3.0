#!/bin/bash

echo "Testing single message flow..."

# Send a single test message
rabbitmqadmin publish \
  routing_key=redcollar.tasks \
  payload='{
    "orderId":"TEST-001",
    "taskType":"STITCH_QUALITY",
    "imageUrl":"https://example.com/sample.jpg",
    "timestamp":"2025-07-30T20:30:00Z"
  }'

echo "Message sent. Check your application logs to see the processing flow."
echo "You should see:"
echo "1. Processing task for orderId: TEST-001"
echo "2. Executed X plugins for orderId: TEST-001"
echo "3. Publishing result messages"
echo "4. Received response messages in ResponseConsumer" 