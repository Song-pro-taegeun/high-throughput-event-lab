#!/usr/bin/env bash

set -euo pipefail

REPOSITORY_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
LOG_DIRECTORY="${LOG_DIR:-${REPOSITORY_ROOT}/logs}"
SERVICES=(member-service product-service cart-service order-service notification-service)

mkdir -p "${LOG_DIRECTORY}"

echo "Spring Boot 실행 파일을 빌드합니다."
"${REPOSITORY_ROOT}/gradlew" -p "${REPOSITORY_ROOT}" bootJar

read -r -a JAVA_OPTIONS <<< "${JAVA_OPTS:--Xms128m -Xmx512m}"
PIDS=()

stop_services() {
  trap - EXIT INT TERM
  echo
  echo "로컬 애플리케이션을 종료합니다."
  for pid in "${PIDS[@]}"; do
    kill "${pid}" 2>/dev/null || true
  done
  wait 2>/dev/null || true
}

trap stop_services EXIT INT TERM

for service in "${SERVICES[@]}"; do
  jar_path="${REPOSITORY_ROOT}/services/${service}/build/libs/${service}-0.1.0-SNAPSHOT.jar"
  echo "${service} 시작"
  LOG_DIR="${LOG_DIRECTORY}" java "${JAVA_OPTIONS[@]}" -jar "${jar_path}" &
  PIDS+=("$!")
done

echo
echo "애플리케이션 5개가 로컬 JVM으로 실행 중입니다. 종료하려면 Ctrl+C를 누르세요."
wait
