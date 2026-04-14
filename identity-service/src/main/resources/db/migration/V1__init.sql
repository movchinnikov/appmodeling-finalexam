CREATE TABLE roles (
    role_id SERIAL PRIMARY KEY,
    role_title VARCHAR(255) NOT NULL,
    role_description VARCHAR(255)
);

CREATE TABLE permissions (
    permission_id SERIAL PRIMARY KEY,
    permission_role_id INT NOT NULL,
    permission_title VARCHAR(255) NOT NULL,
    permission_module VARCHAR(255),
    permission_description VARCHAR(255)
);

CREATE TABLE users (
    user_id SERIAL PRIMARY KEY,
    user_role_id INT,
    user_name VARCHAR(255) NOT NULL,
    user_email VARCHAR(255),
    user_dob DATE,
    user_address VARCHAR(255)
);
