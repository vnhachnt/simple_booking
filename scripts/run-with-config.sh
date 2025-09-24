#!/usr/bin/env bash
set -euo pipefail

CONFIG_PATH="${1:-$(pwd)/config/central-config.sample.json}"
if [ ! -f "$CONFIG_PATH" ]; then
  echo "Config file not found: $CONFIG_PATH"
  exit 1
fi

export ENV_CONFIG_URL="file://$CONFIG_PATH"
echo "Using ENV_CONFIG_URL=$ENV_CONFIG_URL"

./mvnw -q -DskipTests package
java -jar target/booking-0.0.1-SNAPSHOT.jar --spring.profiles.active=dev

