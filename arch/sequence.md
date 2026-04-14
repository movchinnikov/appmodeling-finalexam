%%{init: {'theme':'base', 'themeVariables': { 'primaryColor': '#ffffff', 'primaryBorderColor': '#000000', 'lineColor': '#000000', 'textColor': '#000000', 'mainBkg': '#ffffff', 'nodeBorder': '#000000'}}}%%
sequenceDiagram
    participant UI as Gateway UI
    participant IS as Identity Service
    participant CS as Clinical Service
    participant DB as Postgres (Clinical DB)
    participant K as Kafka Broker

    UI->>IS: POST /api/identity/auth/login
    activate IS
    IS-->>UI: 200 OK (JWT Token)
    deactivate IS

    UI->>UI: Set HTTP-Only Cookie (JWT_TOKEN)

    UI->>CS: POST /api/clinical/patients<br/>(Cookie Filter adds Bearer Token)
    activate CS
    CS->>DB: UnitOfWork: save(Patient)
    CS->>DB: UnitOfWork: save(OutboxMessage)
    DB-->>CS: OK (Transaction Committed)
    CS-->>UI: 200 OK (Patient Details)
    deactivate CS

    loop Every 3 seconds
        CS->>DB: fetch pending outbox events
        DB-->>CS: outbox messages list
        opt Events Exist
            CS->>K: publish(medical-events)
            K-->>CS: ack
            CS->>DB: delete(outboxMessage)
        end
    end
