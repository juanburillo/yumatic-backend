#!/usr/bin/env bash

set -Eeuo pipefail

readonly EXIT_USAGE=2
readonly EXIT_DEPENDENCY=3
readonly EXIT_INVALID_BACKUP=4
readonly EXIT_DATABASE=5
readonly EXIT_RESTORE=6
readonly EXIT_APPLICATION=7

SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_DIR="$(cd -- "${SCRIPT_DIR}/.." && pwd)"
COMPOSE_FILE="${COMPOSE_FILE:-${PROJECT_DIR}/docker-compose.yml}"
ENV_FILE="${ENV_FILE:-${PROJECT_DIR}/.env}"
assume_yes=false
backup_file=''

usage() {
  printf 'Usage: %s [--yes] BACKUP.sql.gz\n' "${0##*/}"
}

fail() {
  local exit_code="$1"
  shift
  printf 'ERROR: %s\n' "$*" >&2
  exit "${exit_code}"
}

while (( $# > 0 )); do
  case "$1" in
    --yes) assume_yes=true ;;
    -h|--help) usage; exit 0 ;;
    -*) usage >&2; fail "${EXIT_USAGE}" "Unknown option: $1" ;;
    *)
      [[ -z "${backup_file}" ]] || fail "${EXIT_USAGE}" 'Only one backup file may be provided'
      backup_file="$1"
      ;;
  esac
  shift
done

[[ -n "${backup_file}" ]] || { usage >&2; exit "${EXIT_USAGE}"; }
[[ -f "${backup_file}" ]] || fail "${EXIT_INVALID_BACKUP}" "Backup file not found: ${backup_file}"
[[ -f "${COMPOSE_FILE}" ]] || fail "${EXIT_USAGE}" "Compose file not found: ${COMPOSE_FILE}"
[[ -f "${ENV_FILE}" ]] || fail "${EXIT_USAGE}" "Environment file not found: ${ENV_FILE}"

for dependency in docker gzip; do
  command -v "${dependency}" >/dev/null 2>&1 || \
    fail "${EXIT_DEPENDENCY}" "Required command not found: ${dependency}"
done
gzip -t -- "${backup_file}" || fail "${EXIT_INVALID_BACKUP}" 'Backup is not a valid gzip file'

if [[ "${assume_yes}" != true ]]; then
  printf 'This will replace the production database and stop the application. Type RESTORE to continue: '
  read -r confirmation
  [[ "${confirmation}" == 'RESTORE' ]] || fail "${EXIT_USAGE}" 'Restore cancelled'
fi

docker compose --env-file "${ENV_FILE}" -f "${COMPOSE_FILE}" stop app >/dev/null || \
  fail "${EXIT_DATABASE}" 'Could not stop the application'

if ! docker compose --env-file "${ENV_FILE}" -f "${COMPOSE_FILE}" exec -T database sh -c \
  'psql --username="$POSTGRES_USER" --dbname=postgres --set=ON_ERROR_STOP=1 --command="SELECT pg_terminate_backend(pid) FROM pg_stat_activity WHERE datname = '\''$POSTGRES_DB'\'' AND pid <> pg_backend_pid();" && dropdb --if-exists --username="$POSTGRES_USER" "$POSTGRES_DB" && createdb --username="$POSTGRES_USER" --owner="$POSTGRES_USER" "$POSTGRES_DB"'; then
  fail "${EXIT_DATABASE}" 'Could not recreate the target database; the application remains stopped'
fi

if ! gzip -dc -- "${backup_file}" | docker compose --env-file "${ENV_FILE}" -f "${COMPOSE_FILE}" exec -T database \
  sh -c 'exec psql --username="$POSTGRES_USER" --dbname="$POSTGRES_DB" --set=ON_ERROR_STOP=1'; then
  fail "${EXIT_RESTORE}" 'Database restore failed; the application remains stopped'
fi

docker compose --env-file "${ENV_FILE}" -f "${COMPOSE_FILE}" up -d --wait --wait-timeout 180 app >/dev/null || \
  fail "${EXIT_APPLICATION}" 'Database was restored, but the application did not start'

printf 'Restore completed from: %s\n' "${backup_file}"
