# Hospital Management System Microservices

## Architecture Overview
The system has been broken down into three core microservices in addition to an API Gateway providing the User Interface.
The backend utilizes Vavr for functional exception handling (`Try`, `Either`), Lombok for boilerplate, and Spring Validation.
At the persistence layer, the UnitOfWork and Repository patterns are applied. Asynchronous communication is implemented using the Outbox pattern with Kafka. No simple emojis used!

## Service Details
- **Identity Service**: Port 19081 `(User, Role, Permission)`
- **Clinical Service**: Port 19082 `(Patient, Doctor, Hospital, Medicine)`
- **Scheduling Service**: Port 19083 `(Appointments)`
- **Gateway/UI**: Port 19080 (Thymeleaf MVC + Gateway)

## Features Included
1. **Outbox Pattern**: The Clinical service saves events locally into an `outbox_messages` table within the same transaction using the UoW. A background task reads these and correctly forwards them to Kafka.
2. **Event-Driven Architecture**: Kafka broker listens on port `19092`. The Scheduling service asynchronously listens to the `medical-events` topics.
3. **Multi-schema Database**: A single PostgreSQL instance operates on port `15432` provisioning schemas seamlessly for `identity_db`, `clinical_db`, and `scheduling_db`.

## How to run
Ensure Docker is installed and running.

1. Navigate to the root directory `appmodeling-finalexam`.
2. Execute the compose script:
   ```bash
   docker-compose up -d --build
   ```
3. Wait approximately 30-40 seconds for containers to initialize and Kafka broker to elect controllers.

## Access
- **UI Web App**: `http://localhost:19080/`
- **Swagger Identity API**: `http://localhost:19081/swagger-ui.html`
- **Swagger Clinical API**: `http://localhost:19082/swagger-ui.html`
- **Swagger Scheduling API**: `http://localhost:19083/swagger-ui.html`
