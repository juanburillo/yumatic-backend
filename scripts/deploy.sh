#!/usr/bin/env bash

set -Eeuo pipefail

readonly PROJECT_DIR="${PROJECT_DIR:-/opt/yumatic}"
readonly ENV_FILE="${ENV_FILE:-${PROJECT_DIR}/.env}"
readonly NEW_IMAGE_TAG="${1:-}"

if [[ ! "${NEW_IMAGE_TAG}" =~ ^[0-9a-f]{40}$ ]]; then
  printf 'ERROR: deployment image tag must be a full Git commit SHA\n' >&2
  exit 2
fi

if [[ ! -f "${ENV_FILE}" ]]; then
  printf 'ERROR: missing %s; complete the documented VPS bootstrap first\n' "${ENV_FILE}" >&2
  exit 2
fi

cd "${PROJECT_DIR}"
previous_image_tag="$(sed -n 's/^IMAGE_TAG=//p' "${ENV_FILE}" | tail -n 1)"

set_image_tag() {
  local image_tag="$1"
  local temporary_env
  temporary_env="$(mktemp "${PROJECT_DIR}/.env.XXXXXX")"

  awk -v image_tag="${image_tag}" '
    BEGIN { updated = 0 }
    /^IMAGE_TAG=/ {
      if (!updated) {
        print "IMAGE_TAG=" image_tag
        updated = 1
      }
      next
    }
    { print }
    END {
      if (!updated) print "IMAGE_TAG=" image_tag
    }
  ' "${ENV_FILE}" > "${temporary_env}"

  chmod 600 "${temporary_env}"
  mv "${temporary_env}" "${ENV_FILE}"
}

show_diagnostics() {
  printf 'Deployment failed; container status follows.\n' >&2
  docker compose --env-file "${ENV_FILE}" ps >&2 || true
  printf 'Last 200 log lines follow.\n' >&2
  docker compose --env-file "${ENV_FILE}" logs --no-color --tail=200 >&2 || true
}

rollback() {
  local failed_exit_code="$?"
  trap - ERR
  show_diagnostics

  if [[ "${previous_image_tag}" =~ ^[0-9a-f]{40}$ && "${previous_image_tag}" != "${NEW_IMAGE_TAG}" ]]; then
    printf 'Rolling back to image tag %s.\n' "${previous_image_tag}" >&2
    set_image_tag "${previous_image_tag}"
    docker compose --env-file "${ENV_FILE}" pull app
    docker compose --env-file "${ENV_FILE}" up -d --wait --wait-timeout 180
    printf 'Rollback completed and services are healthy.\n' >&2
  else
    printf 'No previous immutable image tag is available for rollback.\n' >&2
  fi

  exit "${failed_exit_code}"
}

trap rollback ERR
set_image_tag "${NEW_IMAGE_TAG}"
docker compose --env-file "${ENV_FILE}" config --quiet
docker compose --env-file "${ENV_FILE}" pull
docker compose --env-file "${ENV_FILE}" up -d --wait --wait-timeout 180
trap - ERR

docker compose --env-file "${ENV_FILE}" ps
docker image prune -f
