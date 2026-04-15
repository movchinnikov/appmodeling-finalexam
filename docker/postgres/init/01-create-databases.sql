-- Runs once on first PostgreSQL volume initialization.
CREATE DATABASE iam_db OWNER hospital;
CREATE DATABASE clinical_db OWNER hospital;
CREATE DATABASE scheduling_db OWNER hospital;

GRANT ALL PRIVILEGES ON DATABASE iam_db TO hospital;
GRANT ALL PRIVILEGES ON DATABASE clinical_db TO hospital;
GRANT ALL PRIVILEGES ON DATABASE scheduling_db TO hospital;
