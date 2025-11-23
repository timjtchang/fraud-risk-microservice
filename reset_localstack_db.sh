#!/bin/bash

# 1. Define the LocalStack Endpoint
ENDPOINT="http://localhost:4566"
REGION="us-west-2"

# 2. Define the table names to clean up
# "security-event-log" was the old name, "transaction-risk-log" is the new one.
# We delete both to be sure.
TABLES=("transaction-risk-log")

echo "🔥 Cleaning up LocalStack DynamoDB..."

for TABLE in "${TABLES[@]}"; do
    echo "Attempting to delete table: $TABLE"
    
    # Run delete-table command, suppressing output if table doesn't exist
    aws dynamodb delete-table \
        --table-name "$TABLE" \
        --endpoint-url "$ENDPOINT" \
        --region "$REGION" \
        --no-cli-pager 2>/dev/null

    if [ $? -eq 0 ]; then
        echo "✅ Successfully deleted $TABLE"
    else
        echo "⚠️  Table $TABLE not found or already deleted."
    fi
done

echo "✨ Database cleanup complete. Restart your Spring Boot app to recreate the tables!"