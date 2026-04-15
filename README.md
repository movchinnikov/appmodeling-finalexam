# Hospital Management System (microservices)

Multi-module **Spring Boot 3** project with three domain services (**IAM**, **Clinical**, **Scheduling**), a **GraphQL + Thymeleaf API gateway**, **PostgreSQL + Flyway** per service, **Kafka** with the **transactional outbox** pattern, and **Docker Compose** for local orchestration.

## Ports (host; non-default to reduce clashes)

| Component            | Host port | Notes                                      |
|----------------------|-----------|--------------------------------------------|
| API Gateway (UI+GQL) | **9080**  | Maps to container `8080`                 |
| IAM                  | **9081**  | Maps to container `8081`                 |
| Clinical             | **9082**  | Maps to container `8082`                 |
| Scheduling           | **9083**  | Maps to container `8083`                 |
| PostgreSQL           | **35432** | Maps to container `5432`                 |
| Kafka (from host)    | **39192** | `PLAINTEXT_HOST`; in-cluster: `kafka:9092` |
| Zookeeper            | **32181** | Maps to container `2181`                 |

Local `./gradlew bootRun` defaults match these host ports (`SERVER_PORT`, `DB_PORT`, `KAFKA_BOOTSTRAP` in `application.yml`). Docker Compose sets `SERVER_PORT` inside containers to `8080`–`8083` so service-to-service URLs stay `http://iam-service:8081`, etc.

## Default admin

- Email: `admin@hospital.local`
- Password: `admin`

Created on first IAM startup (see `AdminBootstrap`).

## JWT

All services and the gateway use the same HS256 secret (`JWT_SECRET` / `app.jwt.secret`). The gateway also stores the JWT in an HTTP-only cookie (`hospital_token`) after HTML login.

## Run with Docker Compose

```bash
chmod +x ./run.sh
./run.sh          # start (or: ./run.sh start)
./run.sh restart  # full down + up --build
./run.sh stop     # stop stack
./run.sh logs     # follow all logs; ./run.sh logs api-gateway
```

Or manually: `docker compose up --build -d`.

**Databases:** On first PostgreSQL volume creation, `docker/postgres/init/01-create-databases.sql` runs automatically. **`./run.sh`** (commands `start`, `restart`, `rebuild`) additionally waits for Postgres, **creates** `iam_db`, `clinical_db`, and `scheduling_db` if they are missing (idempotent), and **verifies** that all three exist—otherwise the script exits with an error.

For a **host-installed PostgreSQL** (without Docker), use [`scripts/init-local-databases.sh`](scripts/init-local-databases.sh) with `psql` (set `PGPORT` / `PGHOST` as needed; default `PGPORT=35432` matches this project’s published Docker port).

Then open **http://localhost:9080** (Thymeleaf UI) or **http://localhost:9080/graphiql** (GraphQL).

## Run on the host (development)

1. Create databases (first time only), e.g.:

   ```bash
   chmod +x scripts/init-local-databases.sh
   export PGPASSWORD=hospital
   ./scripts/init-local-databases.sh
   ```

2. Start PostgreSQL and Kafka (or Docker infra only: `docker compose up -d postgres zookeeper kafka`, then `./run.sh start` once to **ensure/verify** DBs inside the container—or run `./scripts/init-local-databases.sh` if you use Postgres on the host).

3. Set `JWT_SECRET` to the same value in every service and the gateway.

4. Point apps at published ports: `DB_PORT=35432`, `KAFKA_BOOTSTRAP=localhost:39192`, `CLINICAL_BASE_URL=http://localhost:9082` (defaults in `application.yml` already use **908x** / **35432** / **39192** when matching this compose file).

5. From the repository root:

   ```bash
   ./gradlew :iam-service:bootRun
   ./gradlew :clinical-service:bootRun
   ./gradlew :scheduling-service:bootRun
   ./gradlew :api-gateway:bootRun
   ```

## GraphQL

- Endpoint: `POST http://localhost:9080/graphql`
- Example (public):

  ```graphql
  query {
    publicDoctors { id name specialization hospitalName description }
  }
  ```

- `myAppointments` requires `Authorization: Bearer <token>`.

## Postman

Import collections from `postman/`:

- `IAM.postman_collection.json`
- `Clinical.postman_collection.json`
- `Scheduling.postman_collection.json`
- `API-Gateway-GraphQL.postman_collection.json`

Set collection variables `baseUrl` / `token` where applicable. Login via IAM, copy `accessToken` into `token` for secured requests.

## Outbox + Kafka topics

| Service    | Topic                         |
|------------|-------------------------------|
| IAM        | `iam.user.events`             |
| Clinical   | `clinical.catalog.events`     |
| Scheduling | `scheduling.appointment.events` |

Scheduling consumes `iam.user.events` to provision **patient** rows when a `PATIENT` user is created in IAM.

Demo consumers:
- Scheduling also consumes `clinical.catalog.events` (logs payload; placeholder for future caching).
- Clinical also consumes `scheduling.appointment.events` (logs payload; placeholder for future analytics/dashboard).

## Role behaviour (summary)

- **Guest**: public doctor list on `/` (gateway) and public REST under clinical `/api/v1/public/*`.
- **Patient**: own appointments; can book for self (scheduling validates patient id).
- **Doctor**: sees patients list; creates appointments for any doctor/patient; **list** appointments only for **own** `doctor_id` (resolved via clinical using JWT).
- **Admin**: full IAM user management; provisions doctors (IAM user + clinical profile); temporary password is **logged at WARN** on the gateway.

## Stack

Java **17** bytecode, **Spring Boot 3.2**, **Hibernate/JPA**, **Flyway**, **Lombok**, **Vavr**, **Kafka**, **GraphQL**, **Thymeleaf**, **RestTemplate** + **Jackson**.
