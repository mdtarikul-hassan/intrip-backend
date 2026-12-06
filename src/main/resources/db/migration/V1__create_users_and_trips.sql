CREATE TABLE users(
    id BIGINT NOT NULL GENERATED ALWAYS AS IDENTITY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL,
    password VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP(6) NOT NULL,
    updated_at TIMESTAMP(6) NOT NULL,
    CONSTRAINT pk_users PRIMARY KEY (id),
    CONSTRAINT uk_users_email UNIQUE (email)
);

CREATE TABLE trips (
    id BIGINT NOT NULL GENERATED ALWAYS AS IDENTITY,
    title VARCHAR(150) NOT NULL,
    destination VARCHAR(150) NOT NULL,
    description VARCHAR(1000),
    start_date TIMESTAMP(6) NOT NULL,
    end_date TIMESTAMP(6) NOT NULL,
    budget DECIMAL(12,2),
    status VARCHAR(20) NOT NULL,
    owner_id BIGINT NOT NULL,
    created_at TIMESTAMP(6) NOT NULL,
    updated_at TIMESTAMP(6) NOT NULL,
    CONSTRAINT pk_trips PRIMARY KEY (id),
    CONSTRAINT fk_trips_owner
        FOREIGN KEY (owner_id) REFERENCES users(id)
);