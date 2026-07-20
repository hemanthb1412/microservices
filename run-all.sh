#!/usr/bin/env bash
# Starts all microservices in dependency order, each in the background.
# Logs go to .run-logs/<service>.log. PIDs saved to .run-logs/<service>.pid
set -u

ROOT="$(cd "$(dirname "$0")" && pwd)"
LOGS="$ROOT/.run-logs"
mkdir -p "$LOGS"

start_service() {
  local dir="$1"
  local name="$2"
  echo "[start] $name ..."
  (cd "$ROOT/$dir" && nohup ./mvnw -q spring-boot:run > "$LOGS/$name.log" 2>&1 &
   echo $! > "$LOGS/$name.pid")
}

# Wait until a TCP port accepts connections (or timeout).
wait_for_port() {
  local port="$1" name="$2" timeout="${3:-180}"
  echo -n "[wait ] $name on :$port "
  for ((i=0; i<timeout; i++)); do
    if nc -z localhost "$port" 2>/dev/null; then echo "UP"; return 0; fi
    sleep 1; echo -n "."
  done
  echo "TIMEOUT"; return 1
}

# 1) Config server first
start_service "config-server" "config-server"
wait_for_port 8889 "config-server" 180 || exit 1

# 2) Eureka discovery
start_service "eureka-server" "eureka"
wait_for_port 8761 "eureka" 180 || exit 1

# 3) Remaining services (depend on config + eureka)
start_service "auth-service"    "auth-service"
start_service "product-service" "product-service"
start_service "order-service"   "order-service"
start_service "payment_service" "payment-service"
start_service "api-gateway"     "api-gateway"

echo
echo "All services launched. Follow logs with:  tail -f .run-logs/<service>.log"
