DROP TABLE users;

CREATE TABLE users (
    id UUID PRIMARY KEY,
    username VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL
);

-- Default admin user: password is 'admin' (bcrypt hashed)
INSERT INTO users (id, username, password, role) VALUES 
('00000000-0000-0000-0000-000000000001', 'admin', '$2a$10$n/pYlHkC8JjJ9e.VfW2i4uA5G94cI6UeR66zG1nJ3u/G7T9F.d50y', 'ADMIN');
