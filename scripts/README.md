# Backup and restore runbook

These scripts are intended to run on the production VPS from the directory that contains `docker-compose.yml` and `.env`. They never contain or print credentials.

## Prerequisites

- Docker Engine with the Compose plugin
- `gzip`
- `rclone`, configured with an external destination outside the VPS
- write access to `/var/backups/yumatic/postgresql` (or the directory selected with `BACKUP_DIR`)

## Backup

Configure an `rclone` remote interactively on the VPS; do not commit its credentials. Test access with `rclone lsd REMOTE:`. Then run:

```bash
BACKUP_RCLONE_DEST='REMOTE:yumatic/postgresql' bash scripts/backup.sh
```

The script creates a UTC-dated plain SQL dump, compresses it with gzip, validates the archive, copies it to the external destination, and only then applies local retention. It keeps 14 local backups by default. Override this with `BACKUP_RETENTION_COUNT`, and use `BACKUP_DIR`, `ENV_FILE`, or `COMPOSE_FILE` when the production layout differs.

Recommended cron entry (daily at 03:15 UTC):

```cron
15 3 * * * BACKUP_RCLONE_DEST='REMOTE:yumatic/postgresql' /usr/bin/bash /opt/yumatic/scripts/backup.sh >>/var/log/yumatic-backup.log 2>&1
```

Exit codes are `2` for configuration, `3` for missing dependencies, `4` for dump/compression, `5` for retention, and `6` for external-copy failures. Monitoring must alert on every non-zero exit. An external-copy failure intentionally leaves the valid local backup in place.

## Restore

Download the chosen archive first and validate its expected date and origin. A restore is destructive: it stops the application, terminates database sessions, drops and recreates the configured database, imports the dump, and starts the application again only after a successful import.

```bash
bash scripts/restore.sh /var/backups/yumatic/postgresql/yumatic-YYYYMMDDTHHMMSSZ.sql.gz
```

The operator must type `RESTORE`. For an already-approved unattended recovery, pass `--yes`. If database recreation or import fails, the application remains stopped to prevent writes to a partial database. Inspect PostgreSQL logs and retry from a known-good archive.

Restore exit codes are `2` for usage/configuration, `3` for missing dependencies, `4` for an invalid archive, `5` for database recreation, `6` for import, and `7` when the restored application cannot be started.

Exercise this procedure periodically on an isolated environment. A successful upload alone does not prove that a backup is restorable.
