#!/usr/bin/env bash
# Start or restart the full stack (Docker Compose). From repo root: ./run.sh | ./run.sh restart
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$ROOT"

if ! command -v docker >/dev/null 2>&1; then
  echo "docker is required" >&2
  exit 1
fi

CMD="${1:-start}"

compose() {
  docker compose "$@"
}

# Build app images one at a time so Gradle/Maven Central do not hit TLS limits in parallel.
build_stack_images() {
  local no_cache=false
  if [[ "${1:-}" == "--no-cache" ]]; then
    no_cache=true
  fi
  for svc in iam-service clinical-service scheduling-service api-gateway; do
    echo "Building image: ${svc}"
    if [[ "$no_cache" == true ]]; then
      compose build --no-cache "$svc"
    else
      compose build "$svc"
    fi
  done
}

# True when all four locally built service images already exist (compose default names: <project>-<service>).
# Uses a heredoc (not bash process substitution) so `sh run.sh` on Linux dash does not choke on `< <(...)`.
app_stack_images_exist() {
  local list n img
  list=$(compose config --images 2>/dev/null | grep -E -- '-(iam-service|clinical-service|scheduling-service|api-gateway)$' || true)
  n=0
  while IFS= read -r img; do
    [[ -z "${img}" ]] && continue
    n=$((n + 1))
    docker image inspect "${img}" >/dev/null 2>&1 || return 1
  done <<EOF
${list}
EOF
  [[ "${n}" -eq 4 ]] || return 1
  return 0
}

# Skip sequential builds when images are present; set FORCE_BUILD=1 to always build.
build_stack_if_missing() {
  if [[ "${FORCE_BUILD:-}" == "1" ]]; then
    echo "FORCE_BUILD=1: building all app images."
    build_stack_images "$@"
    return 0
  fi
  if [[ "${1:-}" == "--no-cache" ]]; then
    build_stack_images --no-cache
    return 0
  fi
  if app_stack_images_exist; then
    echo "App images already present; skipping docker compose build."
    return 0
  fi
  build_stack_images
}

print_stack_urls() {
  echo "UI: http://localhost:9080  GraphiQL: http://localhost:9080/graphiql"
  echo "IAM:9081  Clinical:9082  Scheduling:9083  Postgres:35432  Kafka(host):39192  Zookeeper:32181"
}

wait_for_postgres() {
  local deadline=$((SECONDS + 90))
  echo "Waiting for PostgreSQL (postgres)..."
  while ((SECONDS < deadline)); do
    # Do not use -U hospital here: an old volume may lack that role while the server is still up.
    if compose exec -T postgres pg_isready -q 2>/dev/null; then
      echo "PostgreSQL is ready."
      return 0
    fi
    sleep 2
  done
  echo "PostgreSQL did not become ready within 90s." >&2
  exit 1
}

# How we can run psql as a superuser (exec runs as root by default, so socket "peer" often fails without -u postgres).
POSTGRES_ADMIN_MODE=""

detect_postgres_admin_mode() {
  POSTGRES_ADMIN_MODE=""
  # Old volumes: DB superuser is role "postgres", maps to OS user postgres via peer on the socket.
  if compose exec -T -u postgres postgres psql -d postgres -Atc "SELECT 1" >/dev/null 2>&1; then
    POSTGRES_ADMIN_MODE=peer_postgres
    return 0
  fi
  # Fresh official image: only role POSTGRES_USER; SCRAM/password over TCP is typical.
  if compose exec -T postgres sh -c 'PGPASSWORD="$POSTGRES_PASSWORD" psql -h 127.0.0.1 -U "$POSTGRES_USER" -d postgres -Atc "SELECT 1"' >/dev/null 2>&1; then
    POSTGRES_ADMIN_MODE=tcp_env
    return 0
  fi
  if compose exec -T postgres psql -U hospital -d postgres -Atc "SELECT 1" >/dev/null 2>&1; then
    POSTGRES_ADMIN_MODE=socket_hospital
    return 0
  fi
  if compose exec -T postgres psql -U postgres -d postgres -Atc "SELECT 1" >/dev/null 2>&1; then
    POSTGRES_ADMIN_MODE=socket_postgres
    return 0
  fi
  echo "PostgreSQL is up but this script could not open an admin psql session." >&2
  echo "Tried: peer as OS user postgres, TCP 127.0.0.1 with POSTGRES_USER/PASSWORD, then socket as hospital/postgres." >&2
  echo "Sample errors:" >&2
  compose exec -T -u postgres postgres psql -d postgres -Atc "SELECT 1" 2>&1 | head -3 >&2 || true
  compose exec -T postgres sh -c 'PGPASSWORD="$POSTGRES_PASSWORD" psql -h 127.0.0.1 -U "$POSTGRES_USER" -d postgres -Atc "SELECT 1"' 2>&1 | head -3 >&2 || true
  echo "This usually means the postgres_data volume was created by another stack (different DB users)." >&2
  echo "To skip automatic reset, set: HOSPITAL_SKIP_VOLUME_RESET=1" >&2
  return 1
}

postgres_admin_atc() {
  local q=$1
  case "${POSTGRES_ADMIN_MODE}" in
    peer_postgres)
      compose exec -T -u postgres postgres psql -d postgres -Atc "$q"
      ;;
    tcp_env)
      compose exec -T postgres env PSQL_ATC="$q" sh -c 'PGPASSWORD="$POSTGRES_PASSWORD" psql -h 127.0.0.1 -U "$POSTGRES_USER" -d postgres -Atc "$PSQL_ATC"'
      ;;
    socket_hospital)
      compose exec -T postgres psql -U hospital -d postgres -Atc "$q"
      ;;
    socket_postgres)
      compose exec -T postgres psql -U postgres -d postgres -Atc "$q"
      ;;
    *)
      echo "postgres_admin_atc: POSTGRES_ADMIN_MODE not set" >&2
      exit 1
      ;;
  esac
}

postgres_admin_stdin() {
  case "${POSTGRES_ADMIN_MODE}" in
    peer_postgres)
      compose exec -T -i -u postgres postgres psql -d postgres -v ON_ERROR_STOP=1 -f -
      ;;
    tcp_env)
      compose exec -T -i postgres sh -c 'PGPASSWORD="$POSTGRES_PASSWORD" psql -h 127.0.0.1 -U "$POSTGRES_USER" -d postgres -v ON_ERROR_STOP=1 -f -'
      ;;
    socket_hospital)
      compose exec -T -i postgres psql -U hospital -d postgres -v ON_ERROR_STOP=1 -f -
      ;;
    socket_postgres)
      compose exec -T -i postgres psql -U postgres -d postgres -v ON_ERROR_STOP=1 -f -
      ;;
    *)
      echo "postgres_admin_stdin: POSTGRES_ADMIN_MODE not set" >&2
      exit 1
      ;;
  esac
}

# Existing data dirs ignore POSTGRES_USER; ensure role hospital exists for this compose file.
bootstrap_hospital_role() {
  local cnt
  cnt=$(postgres_admin_atc "SELECT count(*)::int FROM pg_roles WHERE rolname = 'hospital';" 2>/dev/null || echo "0")
  if [[ "${cnt:-0}" == "1" ]]; then
    return 0
  fi
  echo "PostgreSQL has no role 'hospital'; creating it (matches docker-compose POSTGRES_USER)..."
  postgres_admin_stdin <<'EOSQL'
DO $$
BEGIN
  IF NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'hospital') THEN
    CREATE ROLE hospital LOGIN SUPERUSER PASSWORD 'hospital';
  END IF;
END
$$;
EOSQL
}

hospital_atc() {
  local q=$1
  compose exec -T postgres env PSQL_ATC="$q" sh -c 'PGPASSWORD="$POSTGRES_PASSWORD" psql -h 127.0.0.1 -U hospital -d postgres -Atc "$PSQL_ATC"'
}

hospital_exec_sql() {
  local c=$1
  compose exec -T postgres env PSQL_C="$c" sh -c 'PGPASSWORD="$POSTGRES_PASSWORD" psql -h 127.0.0.1 -U hospital -d postgres -v ON_ERROR_STOP=1 -c "$PSQL_C"'
}

ensure_one_database() {
  local db=$1
  local exists
  exists=$(hospital_atc "SELECT 1 FROM pg_database WHERE datname = '${db}';" 2>/dev/null || true)
  if [[ -z "${exists}" ]]; then
    echo "Creating database: ${db}"
    hospital_exec_sql "CREATE DATABASE ${db} OWNER hospital;"
    hospital_exec_sql "GRANT ALL PRIVILEGES ON DATABASE ${db} TO hospital;"
  else
    echo "Database already exists: ${db}"
  fi
}

ensure_databases() {
  ensure_one_database iam_db
  ensure_one_database clinical_db
  ensure_one_database scheduling_db
}

verify_databases() {
  local cnt
  cnt=$(hospital_atc "SELECT count(*)::int FROM pg_database WHERE datname IN ('iam_db','clinical_db','scheduling_db');")
  if [[ "${cnt:-0}" != "3" ]]; then
    echo "Expected 3 databases (iam_db, clinical_db, scheduling_db), got: '${cnt:-}'" >&2
    exit 1
  fi
  echo "Verified databases: iam_db, clinical_db, scheduling_db."
}

postgres_init_and_verify() {
  local reset_done=false

  wait_for_postgres
  until detect_postgres_admin_mode; do
    if [[ "$reset_done" == true ]]; then
      echo "PostgreSQL admin login still fails after recreating volumes. Check Docker logs for postgres." >&2
      exit 1
    fi
    if [[ "${HOSPITAL_SKIP_VOLUME_RESET:-}" == "1" ]]; then
      echo "HOSPITAL_SKIP_VOLUME_RESET=1: not removing volumes. Run: docker compose down -v && ./run.sh" >&2
      exit 1
    fi
    reset_done=true
    echo ""
    echo "Recreating Compose volumes (docker compose down -v). Local PostgreSQL data will be deleted."
    compose down -v --remove-orphans
    compose up -d
    wait_for_postgres
  done

  bootstrap_hospital_role
  ensure_databases
  verify_databases
}

case "$CMD" in
  start | up)
    build_stack_if_missing
    compose up -d
    postgres_init_and_verify
    echo ""
    echo "Stack is up."
    print_stack_urls
    ;;
  restart)
    compose down --remove-orphans
    build_stack_if_missing
    compose up -d
    postgres_init_and_verify
    echo ""
    echo "Restart complete."
    print_stack_urls
    ;;
  stop | down)
    compose down --remove-orphans
    echo "Stack stopped."
    ;;
  ps | status)
    compose ps
    ;;
  logs)
    shift || true
    compose logs -f "$@"
    ;;
  rebuild)
    build_stack_if_missing --no-cache
    compose up -d
    postgres_init_and_verify
    echo ""
    echo "Rebuild and up done."
    print_stack_urls
    ;;
  *)
    echo "Usage: $0 {start|restart|stop|ps|logs [service...]|rebuild}" >&2
    echo "  start   — build app images if missing, then up (default)" >&2
    echo "  restart — down, build if missing, then up" >&2
    echo "  stop    — docker compose down" >&2
    echo "  ps      — show container status" >&2
    echo "  logs    — follow logs (optional service names)" >&2
    echo "  rebuild — no-cache build then up" >&2
    echo "  FORCE_BUILD=1 ./run.sh start|restart — always rebuild app images" >&2
    exit 1
    ;;
esac
