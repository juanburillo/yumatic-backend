#!/usr/bin/env bash

set -Eeuo pipefail

readonly EXIT_CONFIGURATION=2
readonly EXIT_DEPENDENCY=3
readonly EXIT_DUMP=4
readonly EXIT_RETENTION=5
readonly EXIT_REMOTE_COPY=6

SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_DIR="$(cd -- "${SCRIPT_DIR}/.." && pwd)"
COMPOSE_FILE="${COMPOSE_FILE:-${PROJECT_DIR}/docker-compose.yml}"
ENV_FILE="${ENV_FILE:-${PROJECT_DIR}/.env}"
BACKUP_DIR="${BACKUP_DIR:-/var/backups/yumatic/postgresql}"
BACKUP_RETENTION_COUNT="${BACKUP_RETENTION_COUNT:-14}"
BACKUP_RCLONE_DEST="${BACKUP_RCLONE_DEST:-}"
timestamp="$(date -u +'%Y%m%dT%H%M%SZ')"
backup_file="${BACKUP_DIR}/yumatic-${timestamp}.sql.gz"
temporary_file="${backup_file}.partial"

fail() {
  local exit_code="$1"
  shift
  printf 'ERROR: %s\n' "$*" >&2
  exit "${exit_code}"
}

cleanup() {
  rm -f -- "${temporary_file}"
}
trap cleanup EXIT

[[ "${BACKUP_RETENTION_COUNT}" =~ ^[1-9][0-9]*$ ]] || \
  fail "${EXIT_CONFIGURATION}" 'BACKUP_RETENTION_COUNT must be a positive integer'
[[ -n "${BACKUP_RCLONE_DEST}" ]] || \
  fail "${EXIT_CONFIGURATION}" 'BACKUP_RCLONE_DEST is required (for example: ovh-backups:yumatic/postgresql)'
[[ -f "${COMPOSE_FILE}" ]] || fail "${EXIT_CONFIGURATION}" "Compose file not found: ${COMPOSE_FILE}"
[[ -f "${ENV_FILE}" ]] || fail "${EXIT_CONFIGURATION}" "Environment file not found: ${ENV_FILE}"

for dependency in docker gzip rclone; do
  command -v "${dependency}" >/dev/null 2>&1 || \
    fail "${EXIT_DEPENDENCY}" "Required command not found: ${dependency}"
done

mkdir -p -- "${BACKUP_DIR}" || fail "${EXIT_CONFIGURATION}" "Cannot create backup directory: ${BACKUP_DIR}"

if ! docker compose --env-file "${ENV_FILE}" -f "${COMPOSE_FILE}" exec -T database \
  sh -c 'exec pg_dump --clean --if-exists --no-owner --no-privileges --username="$POSTGRES_USER" --dbname="$POSTGRES_DB"' \
  | gzip -9 >"${temporary_file}"; then
  fail "${EXIT_DUMP}" 'pg_dump or compression failed'
fi

gzip -t -- "${temporary_file}" || fail "${EXIT_DUMP}" 'Compressed dump validation failed'
mv -- "${temporary_file}" "${backup_file}" || fail "${EXIT_DUMP}" 'Could not finalize backup file'

if ! rclone copyto --checksum "${backup_file}" "${BACKUP_RCLONE_DEST%/}/$(basename -- "${backup_file}")"; then
  fail "${EXIT_REMOTE_COPY}" 'External backup copy failed; local backup was retained'
fi

mapfile -t old_backups < <(
  find "${BACKUP_DIR}" -maxdepth 1 -type f -name 'yumatic-*.sql.gz' -printf '%T@ %p\n' \
    | sort -nr \
    | tail -n "+$((BACKUP_RETENTION_COUNT + 1))" \
    | cut -d' ' -f2-
)

if (( ${#old_backups[@]} > 0 )) && ! rm -f -- "${old_backups[@]}"; then
  fail "${EXIT_RETENTION}" 'Local backup retention cleanup failed'
fi

trap - EXIT
printf 'Backup completed: %s\n' "${backup_file}"
