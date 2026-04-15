CREATE TABLE roles (
    role_id BIGSERIAL PRIMARY KEY,
    role_title VARCHAR(64) NOT NULL UNIQUE,
    role_description VARCHAR(512)
);

CREATE TABLE users (
    user_id UUID PRIMARY KEY,
    user_role_id BIGINT NOT NULL REFERENCES roles (role_id),
    user_name VARCHAR(255) NOT NULL,
    user_email VARCHAR(255) NOT NULL UNIQUE,
    user_dob DATE,
    user_address VARCHAR(512),
    user_password VARCHAR(255) NOT NULL
);

CREATE INDEX idx_users_email ON users (user_email);
CREATE INDEX idx_users_role ON users (user_role_id);

CREATE TABLE permissions (
    permission_id BIGSERIAL PRIMARY KEY,
    permission_role_id BIGINT NOT NULL REFERENCES roles (role_id),
    permission_title VARCHAR(255) NOT NULL,
    permission_module VARCHAR(255) NOT NULL,
    permission_description VARCHAR(512)
);

CREATE INDEX idx_permissions_role ON permissions (permission_role_id);

CREATE TABLE outbox_event (
    id UUID PRIMARY KEY,
    aggregate_type VARCHAR(100) NOT NULL,
    event_type VARCHAR(100) NOT NULL,
    payload TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    published_at TIMESTAMP
);

CREATE INDEX idx_outbox_unpublished ON outbox_event (published_at) WHERE published_at IS NULL;

INSERT INTO roles (role_id, role_title, role_description)
VALUES (1, 'ADMIN', 'Full system access'),
       (2, 'DOCTOR', 'Clinical staff'),
       (3, 'PATIENT', 'Patient portal');

INSERT INTO permissions (permission_role_id, permission_title, permission_module, permission_description)
VALUES (1, 'manage_users', 'iam', 'Manage users'),
       (1, 'manage_roles', 'iam', 'Manage roles'),
       (2, 'view_patients', 'scheduling', 'View patients'),
       (3, 'view_own_appointments', 'scheduling', 'View own appointments');

SELECT setval(
               pg_get_serial_sequence('roles', 'role_id'),
               (SELECT COALESCE(MAX(role_id), 1) FROM roles));

SELECT setval(
               pg_get_serial_sequence('permissions', 'permission_id'),
               (SELECT COALESCE(MAX(permission_id), 1) FROM permissions));
