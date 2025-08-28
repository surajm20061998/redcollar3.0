#!/bin/bash

echo "Clearing RabbitMQ queues..."

# Clear the response queue (this is where the infinite messages are)
rabbitmqadmin purge queue name=redcollar.tasks.responses

# Also clear the request queue just in case
rabbitmqadmin purge queue name=redcollar.tasks

echo "Queues cleared successfully!"
echo "You can now restart your application and test with a single message." 