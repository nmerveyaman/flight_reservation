CREATE TABLE users (
                       id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                       first_name VARCHAR(100) NOT NULL,
                       last_name VARCHAR(100) NOT NULL,
                       email VARCHAR(255) NOT NULL UNIQUE,
                       password VARCHAR(255) NOT NULL,
                       phone_number VARCHAR(35) NOT NULL,
                       role VARCHAR(20) NOT NULL DEFAULT 'PASSENGER',
                       email_notification BOOLEAN NOT NULL DEFAULT TRUE,
                       sms_notification BOOLEAN NOT NULL DEFAULT FALSE,
                       created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                       updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE airplanes (
                           id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                           tail_number VARCHAR(20) NOT NULL UNIQUE,
                           model VARCHAR(100) NOT NULL,
                           capacity INT NOT NULL CHECK (capacity > 0),
                           airline VARCHAR(100) NOT NULL
);

CREATE TABLE airports (
                          id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                          airport_name VARCHAR(100) NOT NULL,
                          iata_code VARCHAR(3) NOT NULL UNIQUE,
                          city VARCHAR(100) NOT NULL,
                          country VARCHAR(100) NOT NULL
);

CREATE TABLE reservations (
                              id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                              user_id BIGINT NOT NULL REFERENCES users(id),
                              airplane_id BIGINT NOT NULL REFERENCES airplanes(id),
                              departure_airport_id BIGINT NOT NULL REFERENCES airports(id),
                              arrival_airport_id BIGINT NOT NULL REFERENCES airports(id),
                              flight_date DATE NOT NULL,
                              seat_number VARCHAR(10) NOT NULL,
                              status VARCHAR(20) NOT NULL DEFAULT 'CONFIRMED',
                              created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                              CONSTRAINT chk_different_airports CHECK (departure_airport_id <> arrival_airport_id)
);

CREATE UNIQUE INDEX idx_unique_active_seat
    ON reservations (airplane_id, flight_date, seat_number)
    WHERE status <> 'CANCELLED';