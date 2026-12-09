#!/bin/bash
# Load test used to demonstrate autoscaling on GKE.
# Sends 3 minutes of traffic from 50 concurrent users at the product
# list endpoint. Watch it scale in other tabs with:
#   kubectl get hpa bag-app-hpa -w
#   kubectl get pods -w
# Usage: ./loadtest/run_load_test.sh [url]

URL=${1:-https://34-95-105-139.sslip.io/inventory/}

# Install hey (a simple HTTP load generator) if it isn't there yet
command -v hey >/dev/null || go install github.com/rakyll/hey@latest
HEY=$(command -v hey || echo ~/gopath/bin/hey)

$HEY -z 3m -c 50 "$URL"