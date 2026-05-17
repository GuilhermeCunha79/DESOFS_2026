#!/usr/bin/env bash

set -euo pipefail

STACK_NAME="${STACK_NAME:-desofs}"
DEPLOY_ROOT="${DEPLOY_ROOT:-/opt/desofs-api}"
DEPLOYMENT_DIR="${DEPLOY_ROOT}/deployment"
STACK_FILE="${DEPLOYMENT_DIR}/docker-compose.swarm.yml"
RENDERED_STACK_FILE="${DEPLOYMENT_DIR}/docker-compose.rendered.yml"
APP_SERVICE_NAME="${STACK_NAME}_app"
HEALTHCHECK_URL="${HEALTHCHECK_URL:-http://127.0.0.1:8080/actuator/health/readiness}"
DOCKERHUB_USERNAME="${DOCKERHUB_USERNAME:?DOCKERHUB_USERNAME is required}"
DOCKERHUB_TOKEN="${DOCKERHUB_TOKEN:?DOCKERHUB_TOKEN is required}"
APP_IMAGE="${APP_IMAGE:?APP_IMAGE is required}"

require_command() {
  local command_name="$1"

  if ! command -v "${command_name}" >/dev/null 2>&1; then
    echo "Missing required command: ${command_name}" >&2
    exit 1
  fi
}

render_stack() {
  local doppler_cmd=(doppler run)

  if [[ -n "${DOPPLER_PROJECT:-}" ]]; then
    doppler_cmd+=(--project "${DOPPLER_PROJECT}")
  fi
  if [[ -n "${DOPPLER_CONFIG:-}" ]]; then
    doppler_cmd+=(--config "${DOPPLER_CONFIG}")
  fi

  doppler_cmd+=(-- docker compose -f "${STACK_FILE}" config)
  "${doppler_cmd[@]}" > "${RENDERED_STACK_FILE}"
}

wait_for_service_convergence() {
  local timeout_seconds="${1:-300}"
  local start_time
  start_time="$(date +%s)"

  while true; do
    local service_state
    service_state="$(docker service ls --format '{{.Name}} {{.Replicas}}' | awk -v name="${APP_SERVICE_NAME}" '$1 == name { print $2 }')"

    if [[ "${service_state}" == "2/2" ]]; then
      return 0
    fi

    if (( $(date +%s) - start_time >= timeout_seconds )); then
      echo "Timed out waiting for ${APP_SERVICE_NAME} to reach 2/2 replicas. Current state: ${service_state:-unknown}" >&2
      return 1
    fi

    sleep 5
  done
}

wait_for_healthcheck() {
  local timeout_seconds="${1:-180}"
  local start_time
  start_time="$(date +%s)"

  while true; do
    if curl --fail --silent --show-error "${HEALTHCHECK_URL}" | grep -q '"status":"UP"'; then
      return 0
    fi

    if (( $(date +%s) - start_time >= timeout_seconds )); then
      echo "Timed out waiting for readiness endpoint ${HEALTHCHECK_URL} to report UP." >&2
      return 1
    fi

    sleep 5
  done
}

rollback_app_service() {
  if docker service inspect "${APP_SERVICE_NAME}" >/dev/null 2>&1; then
    docker service rollback "${APP_SERVICE_NAME}" || true
  fi
}

main() {
  require_command docker
  require_command doppler
  require_command curl

  if [[ "${DOCKER_SWARM_REQUIRED:-true}" == "true" ]]; then
    local swarm_state
    swarm_state="$(docker info --format '{{.Swarm.LocalNodeState}}')"
    if [[ "${swarm_state}" != "active" ]]; then
      echo "Docker Swarm is not active on the host." >&2
      exit 1
    fi
  fi

  mkdir -p "${DEPLOY_ROOT}"

  echo "${DOCKERHUB_TOKEN}" | docker login --username "${DOCKERHUB_USERNAME}" --password-stdin

  export APP_IMAGE
  render_stack

  docker pull "${APP_IMAGE}"
  docker stack deploy --compose-file "${RENDERED_STACK_FILE}" --prune --with-registry-auth "${STACK_NAME}"

  if ! wait_for_service_convergence || ! wait_for_healthcheck; then
    rollback_app_service
    exit 1
  fi

  docker service inspect "${APP_SERVICE_NAME}" --format '{{json .UpdateStatus}}'
}

main "$@"
