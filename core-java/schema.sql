CREATE TABLE banks (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    bank_code VARCHAR(30) NOT NULL UNIQUE
);

CREATE TABLE accounts (
    id SERIAL PRIMARY KEY,
    account_number VARCHAR(64) NOT NULL UNIQUE,
    holder_name VARCHAR(255) NOT NULL,
    type VARCHAR(20) NOT NULL,
    balance DOUBLE PRECISION NOT NULL,
    bank_id INT NOT NULL REFERENCES banks(id)
);
