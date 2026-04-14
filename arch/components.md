%%{init: {'theme':'base', 'themeVariables': { 'primaryColor': '#ffffff', 'primaryBorderColor': '#000000', 'lineColor': '#000000', 'textColor': '#000000', 'mainBkg': '#ffffff', 'nodeBorder': '#000000', 'clusterBkg': '#ffffff', 'clusterBorder': '#000000'}}}%%
graph TD
  GatewayUI["Gateway UI (Port: 19080)<br/>Contains JWT Cookie Filter"] -->|"REST (Auth / Users)"| IdentityService["Identity Service (Port: 19081)<br/>Tokens & Roles (Spring Security)"]
  GatewayUI -->|"REST (Authorization: Bearer)"| ClinicalService["Clinical Service (Port: 19082)"]
  GatewayUI -->|"REST (Authorization: Bearer)"| SchedulingService["Scheduling Service (Port: 19083)"]

  IdentityService -->|"JDBC"| IdentityDB[("Identity DB (Postgres)")]
  
  ClinicalService -->|"JDBC"| ClinicalDB[("Clinical DB (Postgres)")]
  ClinicalService -->|"Kafka Producer (Outbox)"| KafkaBroker(["Kafka Broker (Port: 19092)"])
  
  SchedulingService -->|"JDBC"| SchedulingDB[("Scheduling DB (Postgres)")]
  SchedulingService <--"Kafka Consumer"--- KafkaBroker

  classDef bw fill:#ffffff,stroke:#000000,color:#000000
  class GatewayUI,IdentityService,ClinicalService,SchedulingService,IdentityDB,ClinicalDB,SchedulingDB,KafkaBroker bw
