#!/usr/bin/env bash
# Creates iam_db, clinical_db, and scheduling_db on a local PostgreSQL instance (first-time setup).
# Usage: export PGPASSWORD=... && ./scripts/init-local-databases.sh
# Default PGPORT=35432 matches docker-compose Postgres publish; use PGPORT=5432 for a local default Postgres.
set -euo pipefail
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT_DIR="$(cd "${SCRIPT_DIR}/.." && pwd)"
export PGHOST="${PGHOST:-localhost}"
# Default matches docker-compose published Postgres port (override if different).
export PGPORT="${PGPORT:-35432}"
export PGUSER="${PGUSER:-hospital}"
export PGDATABASE="${PGDATABASE:-postgres}"
psql -v ON_ERROR_STOP=1 -f "${ROOT_DIR}/docker/postgres/init/01-create-databases.sql"
